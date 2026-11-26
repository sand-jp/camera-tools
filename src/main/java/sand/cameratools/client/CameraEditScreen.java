package sand.cameratools.client;

import java.util.List;
import java.util.Locale;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import sand.cameratools.CameraConfig;
import sand.cameratools.CameraState;
import sand.cameratools.GameCalls;
import sand.cameratools.PlacedStore;
import sand.cameratools.camera.PlacedCamera;
import sand.cameratools.camera.ThirdPersonCamera;

/** One camera's name and, for a following camera, where it sits: changed with the view showing behind. */
public class CameraEditScreen extends Screen {
	private static final String KEY = "camera_tools.edit.";
	private static final int WIDTH = 200;
	private static final int ROW = 24;
	/** The closest the rows come on a short window. */
	private static final int MIN_ROW = 21;
	private int top = 28;

	private final Screen parent;
	private final CameraState.Mode mode;
	private final int at;
	/** The view when the edit was asked for, as a camera of this kind. Null when that view was this camera's own. */
	private final Object view;
	/** The camera to go back to when this closes. Null leaves the one in use. */
	private final CameraState.Saved before;
	private EditBox name;
	private boolean finished;

	public CameraEditScreen(Screen parent, CameraState.Mode mode, int at, Object view) {
		this(parent, mode, at, view, null);
	}

	public CameraEditScreen(Screen parent, CameraState.Mode mode, int at, Object view, CameraState.Saved before) {
		super(Component.translatable(KEY + (mode == CameraState.Mode.MAIN ? "main_title" : "title")));
		this.parent = parent;
		this.mode = mode;
		this.at = at;
		this.view = view;
		this.before = before;
	}

	private ThirdPersonCamera following() {
		if (mode == CameraState.Mode.MAIN) {
			return CameraConfig.current.main;
		}
		List<ThirdPersonCamera> cameras = CameraConfig.current.thirdPerson;
		return mode == CameraState.Mode.THIRD_PERSON && at < cameras.size() ? cameras.get(at) : null;
	}

	private PlacedCamera placed() {
		List<PlacedCamera> cameras = PlacedStore.here();
		return mode == CameraState.Mode.PLACED && at < cameras.size() ? cameras.get(at) : null;
	}

	@Override
	protected void init() {
		ThirdPersonCamera following = following();
		PlacedCamera placed = placed();
		int half = (WIDTH - 4) / 2;
		if (following == null && placed == null) {
			onClose();
			return;
		}
		// At the left edge, so a following camera shows beside it
		int x = following != null ? 10 : width / 2 - WIDTH / 2;
		boolean main = mode == CameraState.Mode.MAIN;
		// Rows above Done, and the gaps after the name and before Done
		int rows = (main ? 0 : 1) + (following != null ? 6 : 0) + (main ? 2 : 0) + 1;
		int gaps = (main ? 0 : 4) + 4;
		top = 28;
		int row = ROW;
		if (top + rows * row + gaps + 24 > height) {
			// A short window: closer, from higher up, so Done stays on it
			top = 22;
			row = Math.max(MIN_ROW, Math.min(ROW, (height - top - gaps - 24) / rows));
		}
		int y = top;
		if (!main) {
			// The main camera has no name of its own
			String shown = name != null ? name.getValue() : following != null ? following.name : placed.name;
			name = new EditBox(font, x, y, WIDTH, 20, Component.translatable(KEY + "name"));
			name.setMaxLength(64);
			name.setValue(shown);
			addRenderableWidget(name);
			y += row + 4;
		}
		if (following != null) {
			// The main camera is set closer: half as far, in finer steps
			double reach = main ? 0.5 : 1;
			double distanceStep = main ? 0.1 : 0.25;
			double shiftStep = main ? 0.05 : 0.1;
			double shift = ThirdPersonCamera.MAX_SHIFT * reach;
			slider(x, y, "distance", ThirdPersonCamera.MIN_DISTANCE * reach, ThirdPersonCamera.MAX_DISTANCE * reach, distanceStep, () -> following.distance, value -> following.distance = value);
			slider(x, y += row, "side", -shift, shift, shiftStep, () -> following.side, value -> following.side = value);
			slider(x, y += row, "height", -shift, shift, shiftStep, () -> following.height, value -> following.height = value);
			slider(x, y += row, "yaw", -180, 180, 1, () -> following.yaw, value -> following.yaw = value);
			slider(x, y += row, "pitch", -180, 180, 1, () -> following.pitch, value -> following.pitch = value);
			y += row;
			addRenderableWidget(Button.builder(mirroredText(following), button -> {
				following.mirrored = !following.mirrored;
				button.setMessage(mirroredText(following));
			}).bounds(x, y, WIDTH, 20).build());
			y += row;
			if (main) {
				CameraConfig.Settings settings = CameraConfig.current;
				slider(x, y, "sneak_drop", 0, CameraConfig.MAX_SNEAK_DROP, 0.05, () -> settings.sneakDrop, value -> settings.sneakDrop = value);
				y += row;
				Button body = addRenderableWidget(Button.builder(bodyText(), button -> {
					settings.mainShowsBody = !settings.mainShowsBody;
					button.setMessage(bodyText());
				}).bounds(x, y, half, 20).build());
				body.setTooltip(Tooltip.create(Component.translatable(KEY + "shows_body.tooltip")));
				Button collides = addRenderableWidget(Button.builder(collidesText(), button -> {
					settings.mainCollides = !settings.mainCollides;
					button.setMessage(collidesText());
				}).bounds(x + WIDTH - half, y, half, 20).build());
				collides.setTooltip(Tooltip.create(Component.translatable(KEY + "collides.tooltip")));
				y += row;
			}
		}
		Button update = addRenderableWidget(Button.builder(Component.translatable(KEY + "update"), button -> {
			if (following != null && view instanceof ThirdPersonCamera now) {
				following.distance = now.distance;
				following.side = now.side;
				following.height = now.height;
				following.yaw = now.yaw;
				following.pitch = now.pitch;
				following.mirrored = now.mirrored;
			} else if (placed != null && view instanceof PlacedCamera now) {
				placed.x = now.x;
				placed.y = now.y;
				placed.z = now.z;
				placed.yaw = now.yaw;
				placed.pitch = now.pitch;
				CameraState.placedMoved(minecraft, at);
			}
			rebuildWidgets();
		}).bounds(x, y, WIDTH, 20).build());
		update.active = view != null;
		update.setTooltip(Tooltip.create(Component.translatable(KEY + (view != null ? "update.tooltip" : "update.same"))));
		y += row;
		if (mode == CameraState.Mode.MAIN) {
			// Its own page back to how it comes, beside Done
			Button reset = addRenderableWidget(Button.builder(Component.translatable(KEY + "reset"), button -> {
				CameraConfig.resetMain();
				rebuildWidgets();
			}).bounds(x, y + 4, half, 20).build());
			reset.setTooltip(Tooltip.create(Component.translatable(KEY + "reset.tooltip")));
			addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(x + WIDTH - half, y + 4, half, 20).build());
		} else {
			addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(x, y + 4, WIDTH, 20).build());
		}
		if (name != null) {
			setInitialFocus(name);
		}
	}

	private static Component bodyText() {
		return Component.translatable(KEY + "shows_body", CameraConfig.current.mainShowsBody ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
	}

	private static Component collidesText() {
		return Component.translatable(KEY + "collides", CameraConfig.current.mainCollides ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
	}

	private void slider(int x, int y, String key, double min, double max, double step, DoubleSupplier get, DoubleConsumer set) {
		addRenderableWidget(new Slider(x, y, WIDTH, min, max, step, get, set,
				value -> Component.translatable(KEY + key, step < 1 ? String.format(Locale.ROOT, "%.2f", value) : String.valueOf((int) value))));
	}

	private static Component mirroredText(ThirdPersonCamera camera) {
		return Component.translatable(KEY + "mirrored", camera.mirrored ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.text(font, title, name != null ? name.getX() : 10, top - 16, 0xFFFFFFFF);
	}

	/** Not dimmed and not blurred: the camera is set by what it shows. */
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		GameCalls.setScreen(minecraft, parent);
	}

	/**
	 * However the screen goes, also when another takes its place: the name is kept as typed, or the old one if it was
	 * left empty, and the camera that was in use is back.
	 */
	@Override
	public void removed() {
		super.removed();
		if (finished) {
			return;
		}
		finished = true;
		String typed = name != null ? name.getValue().strip() : "";
		ThirdPersonCamera following = following();
		PlacedCamera placed = placed();
		if (following != null) {
			if (!typed.isEmpty()) {
				following.name = typed;
			}
			CameraConfig.save();
		} else if (placed != null) {
			if (!typed.isEmpty()) {
				placed.name = typed;
			}
			PlacedStore.save();
		}
		// Not when the view has moved on meanwhile, as by damage: that stays
		if (before != null && (mode != CameraState.Mode.THIRD_PERSON || CameraState.mode() == mode && CameraState.index() == at)) {
			CameraState.restore(minecraft, before);
		}
	}
}

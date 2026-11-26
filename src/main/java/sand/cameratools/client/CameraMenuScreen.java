package sand.cameratools.client;

import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import sand.cameratools.CameraConfig;
import sand.cameratools.CameraKeys;
import sand.cameratools.CameraState;
import sand.cameratools.GameCalls;
import sand.cameratools.PlacedStore;
import sand.cameratools.camera.PlacedCamera;
import sand.cameratools.camera.ThirdPersonCamera;

/**
 * Every camera in one place: the main camera, the free camera and the detached one in a row, the following cameras on
 * the left and this world's placed cameras on the right. A click on a name looks through it. The view shows behind.
 */
public class CameraMenuScreen extends Screen {
	private static final String KEY = "camera_tools.menu.";
	private static final int COLUMN = 200;
	private static final int GAP = 10;
	private static final int ROW = 22;
	private static final int SMALL = 20;
	private static final int TOP = 24;
	private static final int LIST_TOP = 66;
	private static final int FOOTER = 56;

	private final Screen parent;
	/** The first row shown of each list. */
	private int thirdPersonFrom;
	private int placedFrom;

	public CameraMenuScreen(Screen parent) {
		super(Component.translatable(KEY + "title"));
		this.parent = parent;
	}

	private int rows() {
		return Math.max(1, (height - LIST_TOP - FOOTER) / ROW);
	}

	private int left() {
		return width / 2 - COLUMN - GAP / 2;
	}

	private int right() {
		return width / 2 + GAP / 2;
	}

	@Override
	protected void init() {
		// As in the settings: a press here that led to another screen
		setDragging(false);
		int third = (COLUMN * 2 + GAP - 2 * 4) / 3;
		int x = left();
		addRenderableWidget(mode(Component.translatable("camera_tools.camera.main"), CameraState.atMain(minecraft), x, third - SMALL, () -> CameraState.main(minecraft)));
		addRenderableWidget(Button.builder(Component.literal("✎"), button -> {
			ThirdPersonCamera main = CameraConfig.current.main;
			Object view = CameraState.atMain(minecraft) ? null : CameraState.thirdPersonHere(minecraft, main.mirrored);
			CameraState.Saved before = CameraState.saved(minecraft);
			CameraState.main(minecraft);
			GameCalls.setScreen(minecraft, new CameraEditScreen(this, CameraState.Mode.MAIN, 0, view, before));
		}).bounds(x + third - SMALL, TOP, SMALL, SMALL).tooltip(Tooltip.create(Component.translatable(KEY + "edit_main"))).build());
		addRenderableWidget(mode(Component.translatable("camera_tools.camera.free"), CameraState.mode() == CameraState.Mode.FREE, x + third + 4, third, () -> CameraState.free(minecraft)));
		Button detach = addRenderableWidget(mode(Component.translatable("camera_tools.camera.detached"), CameraState.mode() == CameraState.Mode.DETACHED, x + (third + 4) * 2, third,
				() -> CameraState.detach(minecraft)));
		detach.setTooltip(Tooltip.create(Component.translatable(KEY + "detach.tooltip")));

		List<ThirdPersonCamera> following = CameraConfig.current.thirdPerson;
		List<PlacedCamera> placed = PlacedStore.here();
		int rows = rows();
		thirdPersonFrom = Math.max(0, Math.min(thirdPersonFrom, following.size() - rows));
		placedFrom = Math.max(0, Math.min(placedFrom, placed.size() - rows));
		for (int row = 0; row < rows && thirdPersonFrom + row < following.size(); row++) {
			int at = thirdPersonFrom + row;
			row(left(), LIST_TOP + row * ROW, following.get(at).name, CameraState.Mode.THIRD_PERSON, at, following.size());
		}
		for (int row = 0; row < rows && placedFrom + row < placed.size(); row++) {
			int at = placedFrom + row;
			row(right(), LIST_TOP + row * ROW, placed.get(at).name, CameraState.Mode.PLACED, at, placed.size());
		}

		int bottom = height - FOOTER + 6;
		addRenderableWidget(Button.builder(Component.translatable(KEY + "add_third_person"), button -> {
			CameraState.thirdPerson(minecraft, CameraState.registerThirdPerson(minecraft));
			thirdPersonFrom = Integer.MAX_VALUE;
			rebuildWidgets();
		}).bounds(left(), bottom, COLUMN, SMALL).tooltip(Tooltip.create(Component.translatable(KEY + "add_third_person.tooltip"))).build());
		addRenderableWidget(Button.builder(Component.translatable(KEY + "add_placed"), button -> {
			CameraState.registerPlaced(minecraft);
			placedFrom = Integer.MAX_VALUE;
			rebuildWidgets();
		}).bounds(right(), bottom, COLUMN, SMALL).tooltip(Tooltip.create(Component.translatable(KEY + "add_placed.tooltip"))).build());
		addRenderableWidget(Button.builder(Component.translatable(KEY + "settings"), button -> GameCalls.setScreen(minecraft, new CameraSettingsScreen(this)))
				.bounds(left(), bottom + ROW + 2, COLUMN, SMALL).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(right(), bottom + ROW + 2, COLUMN, SMALL).build());
	}

	/** One of the cameras that are not in a list. The one in use is marked. */
	private Button mode(Component name, boolean current, int x, int buttonWidth, Runnable choose) {
		Component text = current ? Component.translatable(KEY + "current", name) : name;
		return Button.builder(text, button -> {
			choose.run();
			onClose();
		}).bounds(x, TOP, buttonWidth, SMALL).build();
	}

	/** A camera's name, which looks through it, then its edit, up, down and delete. */
	private void row(int x, int y, String name, CameraState.Mode mode, int at, int count) {
		boolean current = CameraState.mode() == mode && CameraState.index() == at;
		Component text = current ? Component.translatable(KEY + "current", name) : Component.literal(name);
		int nameWidth = COLUMN - SMALL * 4;
		addRenderableWidget(Button.builder(text, button -> {
			choose(mode, at);
			onClose();
		}).bounds(x, y, nameWidth, SMALL).build());
		addRenderableWidget(Button.builder(Component.literal("✎"), button -> {
			// The view as it is now, before the camera is looked through: what "update to the current view" puts in
			Object view = current ? null : mode == CameraState.Mode.THIRD_PERSON ? CameraState.thirdPersonHere(minecraft, CameraConfig.current.thirdPerson.get(at).mirrored) : CameraState.placedHere(minecraft);
			CameraState.Saved before = CameraState.saved(minecraft);
			if (mode == CameraState.Mode.THIRD_PERSON) {
				// Looked through while it is changed, and only then: the camera in use stays the one it was
				CameraState.thirdPerson(minecraft, at);
			}
			GameCalls.setScreen(minecraft, new CameraEditScreen(this, mode, at, view, before));
		}).bounds(x + nameWidth, y, SMALL, SMALL).tooltip(Tooltip.create(Component.translatable(KEY + "edit"))).build());
		Button up = addRenderableWidget(Button.builder(Component.literal("↑"), button -> move(mode, at, at - 1))
				.bounds(x + nameWidth + SMALL, y, SMALL, SMALL).tooltip(Tooltip.create(Component.translatable(KEY + "up"))).build());
		up.active = at > 0;
		Button down = addRenderableWidget(Button.builder(Component.literal("↓"), button -> move(mode, at, at + 1))
				.bounds(x + nameWidth + SMALL * 2, y, SMALL, SMALL).tooltip(Tooltip.create(Component.translatable(KEY + "down"))).build());
		down.active = at < count - 1;
		addRenderableWidget(Button.builder(Component.literal("×"), button -> GameCalls.setScreen(minecraft, new ConfirmScreen(yes -> {
			if (yes) {
				delete(mode, at);
			}
			GameCalls.setScreen(minecraft, this);
		}, Component.translatable(KEY + "delete.title"), Component.translatable(KEY + "delete.message", name))))
				.bounds(x + nameWidth + SMALL * 3, y, SMALL, SMALL).tooltip(Tooltip.create(Component.translatable(KEY + "delete"))).build());
	}

	private void choose(CameraState.Mode mode, int at) {
		if (mode == CameraState.Mode.THIRD_PERSON) {
			CameraState.thirdPerson(minecraft, at);
		} else {
			CameraState.placed(minecraft, at);
		}
	}

	private List<?> list(CameraState.Mode mode) {
		return mode == CameraState.Mode.THIRD_PERSON ? CameraConfig.current.thirdPerson : PlacedStore.here();
	}

	private static void save(CameraState.Mode mode) {
		if (mode == CameraState.Mode.THIRD_PERSON) {
			CameraConfig.save();
		} else {
			PlacedStore.save();
		}
	}

	private void move(CameraState.Mode mode, int from, int to) {
		Collections.swap(list(mode), from, to);
		CameraState.listChanged(minecraft, mode, from, to);
		save(mode);
		rebuildWidgets();
	}

	private void delete(CameraState.Mode mode, int at) {
		List<?> cameras = list(mode);
		if (at < cameras.size()) {
			cameras.remove(at);
			CameraState.listChanged(minecraft, mode, at, -1);
			save(mode);
		}
	}

	/** The wheel moves the list under the cursor. */
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
			return true;
		}
		int step = scrollY > 0 ? -1 : scrollY < 0 ? 1 : 0;
		if (step == 0) {
			return false;
		}
		if (mouseX < width / 2.0) {
			thirdPersonFrom += step;
		} else {
			placedFrom += step;
		}
		rebuildWidgets();
		return true;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(font, title, width / 2, 8, 0xFFFFFFFF);
		header(graphics, Component.translatable(KEY + "third_person"), left(), CameraConfig.current.thirdPerson.size(), thirdPersonFrom);
		header(graphics, Component.translatable(KEY + "placed"), right(), PlacedStore.here().size(), placedFrom);
	}

	/** The list's name, and which rows of how many when not all fit. */
	private void header(GuiGraphicsExtractor graphics, Component name, int x, int count, int from) {
		graphics.text(font, name, x, LIST_TOP - 12, 0xFFFFFFFF);
		int rows = rows();
		if (count > rows) {
			Component range = Component.translatable(KEY + "range", from + 1, Math.min(count, from + rows), count);
			graphics.text(font, range, x + COLUMN - font.width(range), LIST_TOP - 12, 0xFFA0A0A0);
		} else if (count == 0) {
			graphics.text(font, Component.translatable(KEY + "empty"), x, LIST_TOP + 6, 0xFFA0A0A0);
		}
	}

	/** Dimmed only a little, and not blurred: the cameras are judged by what they show. */
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fill(0, 0, width, height, 0x60000000);
	}

	/** The key that opened it closes it. */
	@Override
	public boolean keyPressed(KeyEvent event) {
		if (super.keyPressed(event)) {
			return true;
		}
		if (CameraKeys.MENU.matches(event)) {
			onClose();
			return true;
		}
		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		GameCalls.setScreen(minecraft, parent);
	}
}

package sand.cameratools.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import sand.cameratools.CameraConfig;
import sand.cameratools.CameraState;
import sand.cameratools.GameCalls;

/** The settings, two to a row, and the way to the cameras. Saved when it closes. */
public class CameraSettingsScreen extends Screen {
	private static final String KEY = "camera_tools.config.";
	private static final int WIDTH = 200;
	private static final int GAP = 10;
	private static final int TOP = 28;
	private static final int ROW = 22;

	private final Screen parent;

	public CameraSettingsScreen(Screen parent) {
		super(Component.translatable(KEY + "title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		// A press that led to another screen left this one marked as dragging: the release went to that screen.
		// Back here, the next move of the mouse would then pull whatever has the focus, as the first slider
		setDragging(false);
		CameraConfig.Settings settings = CameraConfig.current;
		int left = width / 2 - WIDTH - GAP / 2;
		int right = width / 2 + GAP / 2;
		int y = TOP;
		addRenderableWidget(tooltip(new Slider(left, y, WIDTH, CameraConfig.MIN_FREE_SPEED, CameraConfig.MAX_FREE_SPEED, 1, () -> settings.freeSpeed,
				value -> settings.freeSpeed = value, value -> Component.translatable(KEY + "free_speed", (int) value)), "free_speed"));
		addRenderableWidget(tooltip(new Slider(right, y, WIDTH, CameraConfig.MIN_FREE_SPRINT, CameraConfig.MAX_FREE_SPRINT, 0.5, () -> settings.freeSprint,
				value -> settings.freeSprint = value, value -> Component.translatable(KEY + "free_sprint", String.format(Locale.ROOT, "%.1f", value))), "free_sprint"));
		y += ROW;
		addRenderableWidget(tooltip(new Slider(left, y, WIDTH, CameraConfig.MIN_ZOOM, CameraConfig.MAX_ZOOM, 0.5, () -> settings.zoom,
				value -> settings.zoom = value, value -> Component.translatable(KEY + "zoom", String.format(Locale.ROOT, "%.1f", value))), "zoom"));
		addRenderableWidget(toggle(right, y, "zoom_smooth", () -> settings.zoomSmooth, on -> settings.zoomSmooth = on));
		y += ROW;
		addRenderableWidget(toggle(left, y, "zoom_slows_mouse", () -> settings.zoomSlowsMouse, on -> settings.zoomSlowsMouse = on));
		addRenderableWidget(toggle(right, y, "third_person_collides", () -> settings.thirdPersonCollides, on -> settings.thirdPersonCollides = on));
		y += ROW;
		addRenderableWidget(tooltip(Button.builder(soundText(settings), button -> {
			settings.soundAtCamera = !settings.soundAtCamera;
			button.setMessage(soundText(settings));
		}).bounds(left, y, WIDTH, 20).build(), "sound"));
		addRenderableWidget(tooltip(Button.builder(damageText(settings), button -> {
			CameraConfig.DamageReturn[] all = CameraConfig.DamageReturn.values();
			settings.damageReturn = all[(settings.damageReturn.ordinal() + 1) % all.length];
			button.setMessage(damageText(settings));
		}).bounds(right, y, WIDTH, 20).build(), "damage_return"));
		y += ROW;
		Button cameras = addRenderableWidget(Button.builder(Component.translatable(KEY + "cameras"), button -> GameCalls.setScreen(minecraft, new CameraMenuScreen(this)))
				.bounds(left, y, WIDTH, 20).build());
		// The lists are a world's: there is nothing to show from the title screen
		cameras.active = minecraft.level != null && !(parent instanceof CameraMenuScreen);
		if (minecraft.level == null) {
			cameras.setTooltip(Tooltip.create(Component.translatable(KEY + "cameras.no_world")));
		}
		addRenderableWidget(tooltip(Button.builder(Component.translatable(KEY + "reset_cameras"), button -> GameCalls.setScreen(minecraft, new ConfirmScreen(yes -> {
			if (yes) {
				CameraState.resetThirdPerson(minecraft);
			}
			GameCalls.setScreen(minecraft, this);
		}, Component.translatable(KEY + "reset_cameras.title"), Component.translatable(KEY + "reset_cameras.message")))).bounds(right, y, WIDTH, 20).build(), "reset_cameras"));
		y += ROW;
		Button clear = addRenderableWidget(Button.builder(Component.translatable(KEY + "clear_placed"), button -> GameCalls.setScreen(minecraft, new ConfirmScreen(yes -> {
			if (yes) {
				CameraState.clearPlaced(minecraft);
			}
			GameCalls.setScreen(minecraft, this);
		}, Component.translatable(KEY + "clear_placed.title"), Component.translatable(KEY + "clear_placed.message")))).bounds(right, y, WIDTH, 20).build());
		addRenderableWidget(toggle(left, y, "aim_from_camera", () -> settings.aimFromCamera, on -> settings.aimFromCamera = on));
		clear.active = minecraft.level != null;
		y += ROW;
		addRenderableWidget(tooltip(Button.builder(positionText(settings), button -> {
			CameraConfig.Corner[] all = CameraConfig.Corner.values();
			settings.cameraPosition = all[(settings.cameraPosition.ordinal() + 1) % all.length];
			button.setMessage(positionText(settings));
		}).bounds(left, y, WIDTH, 20).build(), "camera_position"));
		clear.setTooltip(Tooltip.create(Component.translatable(KEY + (minecraft.level != null ? "clear_placed.tooltip" : "cameras.no_world"))));

		int bottom = height - 28;
		addRenderableWidget(Button.builder(Component.translatable(KEY + "reset"), button -> {
			CameraConfig.resetToDefaults();
			rebuildWidgets();
		}).bounds(left, bottom, WIDTH, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(right, bottom, WIDTH, 20).build());
	}

	private Button toggle(int x, int y, String key, BooleanSupplier get, Consumer<Boolean> set) {
		return tooltip(Button.builder(toggleText(key, get.getAsBoolean()), button -> {
			set.accept(!get.getAsBoolean());
			button.setMessage(toggleText(key, get.getAsBoolean()));
		}).bounds(x, y, WIDTH, 20).build(), key);
	}

	private static Component soundText(CameraConfig.Settings settings) {
		return Component.translatable(KEY + "sound", Component.translatable(KEY + (settings.soundAtCamera ? "sound.camera" : "sound.character")));
	}

	private static Component positionText(CameraConfig.Settings settings) {
		return Component.translatable(KEY + "camera_position", Component.translatable(KEY + "camera_position." + settings.cameraPosition.name().toLowerCase(Locale.ROOT)));
	}

	private static Component damageText(CameraConfig.Settings settings) {
		return Component.translatable(KEY + "damage_return", Component.translatable(KEY + "damage_return." + settings.damageReturn.name().toLowerCase(Locale.ROOT)));
	}

	private static Component toggleText(String key, boolean on) {
		return Component.translatable(KEY + key, on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
	}

	private static <T extends net.minecraft.client.gui.components.AbstractWidget> T tooltip(T widget, String key) {
		widget.setTooltip(Tooltip.create(Component.translatable(KEY + key + ".tooltip")));
		return widget;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
		// What the mod is, said where its settings are: no switch holds any of it back
		int y = TOP + ROW * 7 + 4;
		for (String line : wrap(Component.translatable(KEY + "notice").getString(), WIDTH * 2 + GAP)) {
			graphics.text(font, line, width / 2 - WIDTH - GAP / 2, y, 0xFFFFD080);
			y += font.lineHeight + 1;
		}
	}

	/**
	 * Lines no wider than given. Words in Latin letters stay whole; other text, as Japanese, breaks between any two
	 * characters. The game's own wrapping breaks at spaces first, which cuts Japanese at its few spaces.
	 */
	private List<String> wrap(String text, int maxWidth) {
		List<String> lines = new ArrayList<>();
		StringBuilder line = new StringBuilder();
		int at = 0;
		while (at < text.length()) {
			int end = at + 1;
			if (text.charAt(at) < 0x80 && text.charAt(at) != ' ') {
				while (end < text.length() && text.charAt(end) < 0x80 && text.charAt(end) != ' ') {
					end++;
				}
			} else if (Character.isHighSurrogate(text.charAt(at)) && end < text.length()) {
				end++;
			}
			String piece = text.substring(at, end);
			at = end;
			if (line.length() > 0 && font.width(line + piece) > maxWidth) {
				lines.add(line.toString().stripTrailing());
				line.setLength(0);
				if (piece.equals(" ")) {
					continue;
				}
			}
			line.append(piece);
		}
		if (line.length() > 0) {
			lines.add(line.toString());
		}
		return lines;
	}

	@Override
	public void onClose() {
		CameraConfig.save();
		GameCalls.setScreen(minecraft, parent);
	}
}

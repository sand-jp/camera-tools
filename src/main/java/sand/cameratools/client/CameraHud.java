package sand.cameratools.client;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import sand.cameratools.CameraConfig;
import sand.cameratools.CameraState;

/** Where a camera away from the character is, in a corner of the screen, when that is set. */
public final class CameraHud {
	private CameraHud() {
	}

	/** The line to show now. Null: none, as with the cameras that follow the character. */
	public static Component text() {
		if (CameraConfig.current.cameraPosition == CameraConfig.Corner.OFF) {
			return null;
		}
		CameraState.Mode mode = CameraState.mode();
		CameraState.Pose seen = CameraState.seen();
		if (seen == null || (mode != CameraState.Mode.FREE && mode != CameraState.Mode.PLACED && mode != CameraState.Mode.DETACHED)) {
			return null;
		}
		Vec3 at = seen.position();
		return Component.translatable("camera_tools.hud.position", number(at.x), number(at.y), number(at.z));
	}

	private static String number(double value) {
		return String.format(Locale.ROOT, "%.1f", value);
	}

	public static void extract(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		Component text = text();
		if (text == null) {
			return;
		}
		CameraConfig.Corner corner = CameraConfig.current.cameraPosition;
		Font font = minecraft.font;
		int width = font.width(text);
		boolean left = corner == CameraConfig.Corner.TOP_LEFT || corner == CameraConfig.Corner.BOTTOM_LEFT;
		boolean top = corner == CameraConfig.Corner.TOP_LEFT || corner == CameraConfig.Corner.TOP_RIGHT;
		int x = left ? 4 : graphics.guiWidth() - width - 4;
		int y = top ? 4 : graphics.guiHeight() - font.lineHeight - 4;
		// As the game's debug lines: a dim box behind light text
		graphics.fill(x - 2, y - 2, x + width + 2, y + font.lineHeight + 1, 0x90505050);
		graphics.text(font, text, x, y, 0xFFE0E0E0, false);
	}
}

package sand.cameratools;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** The zoom while its key is held. The wheel changes how far, and that is kept. */
public final class Zoom {
	/** Each notch of the wheel. */
	private static final double WHEEL_STEP = 1.15;
	/** How fast the view closes in on the wanted zoom, a second. */
	private static final double EASE = 14;

	/** How many times closer the view shows now. 1 is no zoom. */
	private static double shown = 1;
	private static long lastFrame;
	private static boolean changed;

	private Zoom() {
	}

	public static boolean held() {
		return GameCalls.screen(Minecraft.getInstance()) == null && CameraKeys.ZOOM.isDown();
	}

	/** Each frame: the field of view the game worked out, narrowed. */
	public static float apply(float fov) {
		double wanted = held() ? CameraConfig.current.zoom : 1;
		long now = System.nanoTime();
		double seconds = Math.min((now - lastFrame) / 1.0e9, 0.25);
		lastFrame = now;
		if (!CameraConfig.current.zoomSmooth || Math.abs(Math.log(shown / wanted)) < 0.002) {
			shown = wanted;
		} else {
			// Eased on the ratio, so in and out look alike
			shown = wanted * Math.pow(shown / wanted, Math.exp(-seconds * EASE));
		}
		if (shown == 1) {
			return fov;
		}
		return (float) Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(fov) / 2) / shown));
	}

	/** What the mouse's turn is multiplied by. */
	public static double mouseScale() {
		return CameraConfig.current.zoomSlowsMouse ? 1 / shown : 1;
	}

	/** The wheel while zooming. True when it was taken, and the hotbar must not turn. */
	public static boolean scroll(double notches) {
		if (notches == 0 || !held()) {
			return false;
		}
		CameraConfig.current.zoom = Mth.clamp(CameraConfig.current.zoom * Math.pow(WHEEL_STEP, notches), CameraConfig.MIN_ZOOM, CameraConfig.MAX_ZOOM);
		changed = true;
		return true;
	}

	/** Saved once the key is let go, not at each notch. */
	static void tick() {
		if (changed && !held()) {
			changed = false;
			CameraConfig.save();
		}
	}
}

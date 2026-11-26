package sand.cameratools.camera;

/** A camera that follows the player: where it sits from the eyes, and how far it is turned from where they look. */
public final class ThirdPersonCamera {
	public static final double MIN_DISTANCE = -8;
	public static final double MAX_DISTANCE = 32;
	public static final double MAX_SHIFT = 8;
	/** What a file may hold. Wider than the sliders: a camera saved from far off stays where it was. */
	private static final double LIMIT = 256;

	public String name = "";
	/** Back along the camera's own line of sight. Below zero it sits ahead of the player. */
	public double distance = 4;
	/** To the left on the camera's screen. */
	public double side;
	/** Up on the camera's screen. */
	public double height;
	public double yaw;
	/** Added to where the player looks, so up to a half turn: looking down, a camera can still look up. */
	public double pitch;
	/** Looks back at the player's face, as the game's own front view. */
	public boolean mirrored;

	public ThirdPersonCamera() {
	}

	public ThirdPersonCamera(String name, double distance, boolean mirrored) {
		this.name = name;
		this.distance = distance;
		this.mirrored = mirrored;
	}

	/** At the eyes, looking where they look: the game's own first person. */
	public boolean atEyes() {
		return distance == 0 && side == 0 && height == 0 && yaw == 0 && pitch == 0 && !mirrored;
	}

	/** After it was read from a file: nothing missing, nothing out of range. */
	public void repair() {
		if (name == null) {
			name = "";
		}
		distance = clamp(distance, -LIMIT, LIMIT);
		side = clamp(side, -LIMIT, LIMIT);
		height = clamp(height, -LIMIT, LIMIT);
		yaw = CameraMath.wrapDegrees(finite(yaw));
		pitch = clamp(pitch, -180, 180);
	}

	private static double finite(double value) {
		return Double.isFinite(value) ? value : 0;
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, finite(value)));
	}
}

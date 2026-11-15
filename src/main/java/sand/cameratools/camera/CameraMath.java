package sand.cameratools.camera;

/**
 * Where a following camera sits, in the game's angles: yaw 0 looks along +z and grows clockwise seen from above,
 * pitch grows downward. Nothing of the game is used here.
 */
public final class CameraMath {
	private CameraMath() {
	}

	/** A camera's place from the eyes and its angles: {x, y, z} of the pivot, {x, y, z} of the camera, yaw, pitch. */
	public record Pose(double pivotX, double pivotY, double pivotZ, double x, double y, double z, double yaw, double pitch) {
	}

	public static double wrapDegrees(double degrees) {
		double wrapped = degrees % 360;
		if (wrapped >= 180) {
			wrapped -= 360;
		}
		if (wrapped < -180) {
			wrapped += 360;
		}
		return wrapped;
	}

	/** The unit vector a camera looks along. */
	public static double[] forward(double yaw, double pitch) {
		double y = Math.toRadians(yaw);
		double p = Math.toRadians(pitch);
		return new double[] {-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)};
	}

	/** The level unit vector to a camera's left. */
	public static double[] left(double yaw) {
		double y = Math.toRadians(yaw);
		return new double[] {Math.cos(y), 0, Math.sin(y)};
	}

	/** The unit vector that is up on a camera's screen. */
	public static double[] up(double yaw, double pitch) {
		double[] f = forward(yaw, pitch);
		double[] l = left(yaw);
		return new double[] {f[1] * l[2] - f[2] * l[1], f[2] * l[0] - f[0] * l[2], f[0] * l[1] - f[1] * l[0]};
	}

	/** Where the camera goes, with the eyes at the origin, for a player looking along the given angles. */
	public static Pose pose(ThirdPersonCamera camera, double playerYaw, double playerPitch) {
		double yaw = camera.mirrored ? playerYaw + 180 + camera.yaw : playerYaw + camera.yaw;
		double pitch = Math.max(-90, Math.min(90, (camera.mirrored ? -playerPitch : playerPitch) + camera.pitch));
		double[] left = left(yaw);
		double[] up = up(yaw, pitch);
		double[] forward = forward(yaw, pitch);
		double pivotX = left[0] * camera.side + up[0] * camera.height;
		double pivotY = left[1] * camera.side + up[1] * camera.height;
		double pivotZ = left[2] * camera.side + up[2] * camera.height;
		return new Pose(pivotX, pivotY, pivotZ, pivotX - forward[0] * camera.distance, pivotY - forward[1] * camera.distance,
				pivotZ - forward[2] * camera.distance, yaw, pitch);
	}

	/**
	 * The following camera that sits where a camera is now: (x, y, z) from the eyes, looking along the camera's
	 * angles, for a player looking along theirs. The values are left as they come, not cut to the ranges.
	 */
	public static ThirdPersonCamera fromPose(double x, double y, double z, double cameraYaw, double cameraPitch, double playerYaw, double playerPitch) {
		return fromPose(x, y, z, cameraYaw, cameraPitch, playerYaw, playerPitch, false);
	}

	/** The same view, held as a camera that looks back at the player's face or as one that does not. */
	public static ThirdPersonCamera fromPose(double x, double y, double z, double cameraYaw, double cameraPitch, double playerYaw, double playerPitch,
			boolean mirrored) {
		ThirdPersonCamera camera = new ThirdPersonCamera();
		camera.mirrored = mirrored;
		camera.yaw = wrapDegrees(cameraYaw - playerYaw - (mirrored ? 180 : 0));
		camera.pitch = cameraPitch - (mirrored ? -playerPitch : playerPitch);
		double[] left = left(cameraYaw);
		double[] up = up(cameraYaw, cameraPitch);
		double[] forward = forward(cameraYaw, cameraPitch);
		// The three are at right angles, so each part is read off on its own
		camera.side = x * left[0] + y * left[1] + z * left[2];
		camera.height = x * up[0] + y * up[1] + z * up[2];
		camera.distance = -(x * forward[0] + y * forward[1] + z * forward[2]);
		return camera;
	}
}

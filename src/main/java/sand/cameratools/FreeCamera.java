package sand.cameratools;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import sand.cameratools.camera.CameraMath;

/** The camera that flies by the movement keys and the mouse, through anything, while the player stays put. */
public final class FreeCamera {
	/** How much of the way to the wanted speed each tick: a short glide in and out. */
	private static final double EASE = 0.5;
	/** The game's own degrees for one unit of mouse turn. */
	private static final double TURN = 0.15;

	private static Vec3 position = Vec3.ZERO;
	private static Vec3 before = Vec3.ZERO;
	private static Vec3 speed = Vec3.ZERO;
	private static float yaw;
	private static float pitch;
	/** The keys held this tick, taken from the player. Used once: a tick the player did not run moves nothing. */
	private static Input held = Input.EMPTY;

	private FreeCamera() {
	}

	static void start(Vec3 at, float atYaw, float atPitch) {
		position = at;
		before = at;
		speed = Vec3.ZERO;
		yaw = atYaw;
		pitch = Mth.clamp(atPitch, -90, 90);
		held = Input.EMPTY;
	}

	/** The movement keys, which the player does not get. */
	public static void take(Input keys) {
		held = keys;
	}

	/** The mouse, as it would turn the player. */
	public static void turn(double x, double y) {
		yaw += (float) (x * TURN);
		pitch = Mth.clamp(pitch + (float) (y * TURN), -90, 90);
	}

	/** Level along where it looks, as a spectator flies: jump and sneak go straight up and down. */
	static void tick() {
		Input keys = held;
		held = Input.EMPTY;
		before = position;
		double ahead = (keys.forward() ? 1 : 0) - (keys.backward() ? 1 : 0);
		double aside = (keys.left() ? 1 : 0) - (keys.right() ? 1 : 0);
		double up = (keys.jump() ? 1 : 0) - (keys.shift() ? 1 : 0);
		double[] forward = CameraMath.forward(yaw, 0);
		double[] left = CameraMath.left(yaw);
		Vec3 level = new Vec3(forward[0] * ahead + left[0] * aside, 0, forward[2] * ahead + left[2] * aside);
		if (level.lengthSqr() > 1) {
			level = level.normalize();
		}
		double perTick = CameraConfig.current.freeSpeed / 20 * (keys.sprint() ? CameraConfig.current.freeSprint : 1);
		Vec3 wanted = new Vec3(level.x, up, level.z).scale(perTick);
		speed = speed.add(wanted.subtract(speed).scale(EASE));
		if (speed.lengthSqr() < 1.0e-8) {
			speed = Vec3.ZERO;
		}
		position = position.add(speed);
	}

	static Vec3 position(float partialTick) {
		return before.lerp(position, partialTick);
	}

	static float yaw() {
		return yaw;
	}

	static float pitch() {
		return pitch;
	}
}

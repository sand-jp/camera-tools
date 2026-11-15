package sand.cameratools.api;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import sand.cameratools.CameraState;

/**
 * For other mods: where the screen looks from, which with this mod's cameras is not where the player looks. A compass
 * or a map that should follow the screen reads it here. These names stay the same between versions.
 *
 * <p>Without depending on this mod, the game's own {@code Minecraft.gameRenderer.mainCamera()} ({@code getMainCamera()} in Minecraft 26.1) gives the same position
 * and rotation: this mod puts its cameras there.
 */
public final class CameraToolsApi {
	private CameraToolsApi() {
	}

	/** One of this mod's cameras is in use: the view is not the game's own first or third person. */
	public static boolean isCustomCamera() {
		return CameraState.custom();
	}

	/** The camera is flown with the movement keys, and the player stands still. */
	public static boolean isFreeCamera() {
		return CameraState.free();
	}

	/** A frame was drawn in this world, so the values below are of it. */
	public static boolean hasView() {
		return CameraState.seen() != null;
	}

	/** Where the last frame was drawn from, whichever camera. The origin before any frame. */
	public static Vec3 position() {
		CameraState.Pose seen = CameraState.seen();
		return seen != null ? seen.position() : Vec3.ZERO;
	}

	/** The view's yaw in degrees, as an entity's: 0 looks south, 90 west. From -180 up to 180. */
	public static float yaw() {
		CameraState.Pose seen = CameraState.seen();
		return seen != null ? Mth.wrapDegrees(seen.yaw()) : 0;
	}

	/** The view's pitch in degrees, as an entity's: 90 looks down. */
	public static float pitch() {
		CameraState.Pose seen = CameraState.seen();
		return seen != null ? seen.pitch() : 0;
	}
}

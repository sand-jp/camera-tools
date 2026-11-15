package sand.cameratools;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import sand.cameratools.camera.ThirdPersonCamera;

/** The settings and the following cameras, the same in every world. */
public final class CameraConfig {
	public static final double MIN_FREE_SPEED = 1;
	public static final double MAX_FREE_SPEED = 100;
	public static final double MIN_FREE_SPRINT = 1;
	public static final double MAX_FREE_SPRINT = 10;
	public static final double MIN_ZOOM = 1.5;
	public static final double MAX_ZOOM = 50;
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("camera_tools.json");

	public static Settings current = new Settings();

	private CameraConfig() {
	}

	public enum DamageReturn {
		/** Every camera of this mod. */
		ALL,
		/** The cameras away from the character: free, detached, placed. A following camera stays. */
		NOT_THIRD_PERSON,
		OFF
	}

	public static final class Settings {
		/** Blocks a second. */
		public double freeSpeed = 11;
		/** Times as fast with the sprint key held. */
		public double freeSprint = 2.5;
		public double zoom = 4;
		public boolean zoomSmooth = true;
		/** The mouse turns the view less while zoomed in, by as much as the zoom. */
		public boolean zoomSlowsMouse = true;
		/** The following cameras stop at walls, as the game's own does. */
		public boolean thirdPersonCollides = true;
		/** Sounds are heard from the camera, as the game does. Off: from the character, wherever the camera is. */
		public boolean soundAtCamera = true;
		/** Which cameras taking damage leaves, back to first person. Not the name of the on-off setting it was at first. */
		public DamageReturn damageReturn = DamageReturn.NOT_THIRD_PERSON;
		/** The first two following cameras were put in once: deleting them does not bring them back. */
		public boolean seeded;
		public List<ThirdPersonCamera> thirdPerson = new ArrayList<>();

		void repair() {
			freeSpeed = clamp(freeSpeed, MIN_FREE_SPEED, MAX_FREE_SPEED, 11);
			freeSprint = clamp(freeSprint, MIN_FREE_SPRINT, MAX_FREE_SPRINT, 2.5);
			zoom = clamp(zoom, MIN_ZOOM, MAX_ZOOM, 4);
			if (damageReturn == null) {
				damageReturn = DamageReturn.NOT_THIRD_PERSON;
			}
			if (thirdPerson == null) {
				thirdPerson = new ArrayList<>();
			}
			thirdPerson.removeIf(camera -> camera == null);
			thirdPerson.forEach(ThirdPersonCamera::repair);
		}

		private static double clamp(double value, double min, double max, double fallback) {
			return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : fallback;
		}
	}

	public static void load() {
		Settings loaded = JsonFiles.read(PATH, Settings.class);
		if (loaded != null) {
			loaded.repair();
			current = loaded;
		}
	}

	public static void save() {
		JsonFiles.write(PATH, current);
	}

	/** The settings back to how they come. The cameras stay. */
	public static void resetToDefaults() {
		Settings fresh = new Settings();
		fresh.seeded = current.seeded;
		fresh.thirdPerson = current.thirdPerson;
		current = fresh;
	}
}

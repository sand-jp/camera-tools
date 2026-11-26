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
	/** The game's own, standing eyes to sneaking ones. */
	public static final double GAMES_SNEAK_DROP = 0.35;
	public static final double MAX_SNEAK_DROP = 1.2;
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

	/** Where on the screen a line goes. */
	public enum Corner {
		OFF,
		TOP_LEFT,
		TOP_RIGHT,
		BOTTOM_LEFT,
		BOTTOM_RIGHT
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
		/** Where first person sees from: at the eyes until shifted or turned. */
		public ThirdPersonCamera main = new ThirdPersonCamera("", 0, false);
		/** The player aims along the main camera's line, not from the eyes. */
		public boolean aimFromCamera = true;
		/** How far the main camera goes down while sneaking. */
		public double sneakDrop = GAMES_SNEAK_DROP;
		/** The main camera shows the character and not the hand, as a following camera. */
		public boolean mainShowsBody;
		/** Where the free, placed and detached cameras' coordinates show. */
		public Corner cameraPosition = Corner.OFF;
		/** The main camera stops at walls, on its own: not the following cameras' setting. */
		public boolean mainCollides = true;
		/** The first two following cameras were put in once: deleting them does not bring them back. */
		public boolean seeded;
		public List<ThirdPersonCamera> thirdPerson = new ArrayList<>();

		/** The sneak drop is left to the game: its own, also for players made larger or smaller. */
		public boolean sneakDropIsGames() {
			return Math.abs(sneakDrop - GAMES_SNEAK_DROP) < 1.0e-6;
		}

		void repair() {
			freeSpeed = clamp(freeSpeed, MIN_FREE_SPEED, MAX_FREE_SPEED, 11);
			freeSprint = clamp(freeSprint, MIN_FREE_SPRINT, MAX_FREE_SPRINT, 2.5);
			zoom = clamp(zoom, MIN_ZOOM, MAX_ZOOM, 4);
			sneakDrop = clamp(sneakDrop, 0, MAX_SNEAK_DROP, GAMES_SNEAK_DROP);
			if (cameraPosition == null) {
				cameraPosition = Corner.OFF;
			}
			if (damageReturn == null) {
				damageReturn = DamageReturn.NOT_THIRD_PERSON;
			}
			if (thirdPerson == null) {
				thirdPerson = new ArrayList<>();
			}
			if (main == null) {
				main = new ThirdPersonCamera("", 0, false);
			}
			main.repair();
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

	/** The main camera back to how it comes: at the eyes, as the game's first person. */
	public static void resetMain() {
		Settings fresh = new Settings();
		current.main = fresh.main;
		current.sneakDrop = fresh.sneakDrop;
		current.mainShowsBody = fresh.mainShowsBody;
		current.mainCollides = fresh.mainCollides;
	}

	/** The settings back to how they come. The cameras stay. */
	public static void resetToDefaults() {
		Settings fresh = new Settings();
		fresh.seeded = current.seeded;
		fresh.thirdPerson = current.thirdPerson;
		fresh.main = current.main;
		fresh.mainShowsBody = current.mainShowsBody;
		fresh.sneakDrop = current.sneakDrop;
		fresh.mainCollides = current.mainCollides;
		current = fresh;
	}
}

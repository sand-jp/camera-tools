package sand.cameratools;

import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import sand.cameratools.camera.CameraMath;
import sand.cameratools.camera.PlacedCamera;
import sand.cameratools.camera.ThirdPersonCamera;
import sand.cameratools.client.CameraMenuScreen;

/**
 * Which camera the view is from. Every camera of this mod runs as the game's third-person view from behind, so the
 * player's body shows and the hand does not, with the camera then put where this says. The perspective key leaves
 * them all, back to first person.
 */
public final class CameraState {
	public enum Mode {
		/** The game's own cameras. In first person, the main camera's shift and turn if it has any. */
		VANILLA,
		/** The main camera with the character shown: as a following camera. */
		MAIN,
		THIRD_PERSON,
		PLACED,
		FREE,
		/** Left where the view was. The player moves as usual. */
		DETACHED
	}

	/** Which camera was in use, to go back to it. */
	public record Saved(Mode mode, int index, Pose fixed, CameraType type, ClientLevel level) {
	}

	/** Where a camera is and how it looks. */
	public record Pose(Vec3 position, float yaw, float pitch) {
	}

	/** Round the line to the camera, as the game's own third person: no corner of the near plane ends up in a wall. */
	private static final float CLIP_MARGIN = 0.1F;

	private static Mode mode = Mode.VANILLA;
	/** Which of the list, for the cameras that have one. */
	private static int index;
	private static Pose fixed = new Pose(Vec3.ZERO, 0, 0);
	/** Where the view was last drawn from, whichever camera. Null until a frame was drawn in this world. */
	private static Pose seen;
	/** The player's eyes and where they looked, in that same frame. */
	private static Pose seenPlayer;
	private static ClientLevel level;
	/** The player's hurt time a tick ago: it jumps up when damage is taken. */
	private static int hurtTime;

	private CameraState() {
	}

	public static Mode mode() {
		return mode;
	}

	public static int index() {
		return index;
	}

	public static boolean free() {
		return mode == Mode.FREE;
	}

	/** The view was drawn from a camera of this mod. */
	public static boolean custom() {
		return mode != Mode.VANILLA;
	}

	public static Pose seen() {
		return seen;
	}

	/** Each tick, before the game's own keys. */
	public static void tick(Minecraft minecraft) {
		if (minecraft.level != level) {
			// The cameras tied to a place do not carry over to another world or dimension
			level = minecraft.level;
			seen = null;
			seenPlayer = null;
			if (mode == Mode.PLACED || mode == Mode.FREE || mode == Mode.DETACHED) {
				leave(minecraft);
			}
		}
		if (minecraft.level == null || minecraft.player == null) {
			return;
		}
		seed();
		if (mode == Mode.MAIN && minecraft.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
			// The perspective key from the main camera: it stands for first person, so on to the game's back view
			mode = Mode.VANILLA;
			minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		} else if (custom() && minecraft.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
			// The perspective key was pressed
			leave(minecraft);
		}
		settleMain(minecraft);
		if (mode == Mode.THIRD_PERSON && index >= CameraConfig.current.thirdPerson.size()) {
			leave(minecraft);
		}
		int hurt = minecraft.player.hurtTime;
		CameraConfig.DamageReturn leaves = CameraConfig.current.damageReturn;
		if (hurt > hurtTime && custom() && mode != Mode.MAIN && (leaves == CameraConfig.DamageReturn.ALL || (leaves == CameraConfig.DamageReturn.NOT_THIRD_PERSON && mode != Mode.THIRD_PERSON))) {
			// Hit while looking from somewhere else: back to what the character sees
			main(minecraft);
		}
		hurtTime = hurt;
		if (mode == Mode.FREE) {
			FreeCamera.tick();
		}
		Zoom.tick();
		// One key for both: the menu from the main camera, back to the main camera from any other
		boolean shared = CameraKeys.MENU.same(CameraKeys.MAIN);
		while (CameraKeys.MENU.consumeClick()) {
			if (shared && !atMain(minecraft)) {
				main(minecraft);
			} else if (GameCalls.screen(minecraft) == null) {
				settle(minecraft);
				GameCalls.setScreen(minecraft, new CameraMenuScreen(null));
			}
		}
		while (CameraKeys.MAIN.consumeClick()) {
			if (!shared) {
				main(minecraft);
			}
		}
		while (CameraKeys.CYCLE_THIRD_PERSON.consumeClick()) {
			cycleThirdPerson(minecraft);
		}
		while (CameraKeys.CYCLE_PLACED.consumeClick()) {
			cyclePlaced(minecraft);
		}
	}

	/** The game's own back and front views, once, in the player's language: they can be changed or deleted like any. */
	private static void seed() {
		CameraConfig.Settings settings = CameraConfig.current;
		if (settings.seeded) {
			return;
		}
		settings.seeded = true;
		if (settings.thirdPerson.isEmpty()) {
			settings.thirdPerson.add(new ThirdPersonCamera(I18n.get("camera_tools.seed.back"), 4, false));
			settings.thirdPerson.add(new ThirdPersonCamera(I18n.get("camera_tools.seed.front"), 4, true));
		}
		CameraConfig.save();
	}

	/** Back to the main camera. */
	private static void leave(Minecraft minecraft) {
		mode = Mode.VANILLA;
		minecraft.options.setCameraType(CameraType.FIRST_PERSON);
		settleMain(minecraft);
	}

	/** First person is the main camera: shown from outside when it shows the character, and not when it does not. */
	private static void settleMain(Minecraft minecraft) {
		boolean body = CameraConfig.current.mainShowsBody;
		if (body && mode == Mode.VANILLA && minecraft.options.getCameraType() == CameraType.FIRST_PERSON) {
			enter(minecraft, Mode.MAIN, 0);
		} else if (!body && mode == Mode.MAIN) {
			mode = Mode.VANILLA;
			minecraft.options.setCameraType(CameraType.FIRST_PERSON);
		}
	}

	/** Seen as third person, aiming along the camera's line: the crosshair is drawn as in first person. */
	public static boolean aimsFromCamera() {
		return CameraConfig.current.aimFromCamera && seen != null && mode == Mode.MAIN;
	}

	/**
	 * The line the player aims along, when it is the main camera's: it takes the place of the game's first person.
	 * Null: the game's own, from the eyes. Seen as first person it starts at the camera; seen as third person, where
	 * it passes nearest the eyes, not behind the camera. The other cameras aim as the game does.
	 */
	public static Aim.Line aim(Minecraft minecraft, Vec3 eyes) {
		boolean firstPerson = CameraConfig.current.aimFromCamera && seen != null && mode == Mode.VANILLA
				&& minecraft.options.getCameraType() == CameraType.FIRST_PERSON && mainMoved();
		if (!firstPerson && !aimsFromCamera()) {
			return null;
		}
		Vec3 direction = Vec3.directionFromRotation(seen.pitch(), seen.yaw());
		if (firstPerson) {
			return new Aim.Line(seen.position(), direction);
		}
		double along = Math.max(0, eyes.subtract(seen.position()).dot(direction));
		return new Aim.Line(seen.position().add(direction.scale(along)), direction);
	}

	/** The view is from the main camera. */
	public static boolean atMain(Minecraft minecraft) {
		return mode == Mode.MAIN || mode == Mode.VANILLA && minecraft.options.getCameraType() == CameraType.FIRST_PERSON;
	}

	private static void enter(Minecraft minecraft, Mode to, int at) {
		mode = to;
		index = at;
		minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
	}

	public static Saved saved(Minecraft minecraft) {
		return new Saved(mode, index, fixed, minecraft.options.getCameraType(), minecraft.level);
	}

	/** Back to the camera that was in use, as it was left: a free camera is where it had flown to. */
	public static void restore(Minecraft minecraft, Saved saved) {
		if (saved.level() != minecraft.level && saved.mode() != Mode.VANILLA && saved.mode() != Mode.THIRD_PERSON) {
			// It was tied to a place that is gone
			leave(minecraft);
			return;
		}
		mode = saved.mode();
		index = saved.index();
		fixed = saved.fixed();
		minecraft.options.setCameraType(saved.type());
	}

	/** The following cameras back to the two that come with the mod. */
	public static void resetThirdPerson(Minecraft minecraft) {
		if (mode == Mode.THIRD_PERSON) {
			leave(minecraft);
		}
		CameraConfig.Settings settings = CameraConfig.current;
		settings.thirdPerson.clear();
		settings.seeded = false;
		seed();
	}

	/** Every placed camera of this world and dimension is deleted. */
	public static void clearPlaced(Minecraft minecraft) {
		if (mode == Mode.PLACED) {
			leave(minecraft);
		}
		PlacedStore.here().clear();
		PlacedStore.save();
	}

	public static void main(Minecraft minecraft) {
		leave(minecraft);
		say(minecraft, Component.translatable("camera_tools.camera.main"));
	}

	public static void thirdPerson(Minecraft minecraft, int at) {
		List<ThirdPersonCamera> cameras = CameraConfig.current.thirdPerson;
		if (at < 0 || at >= cameras.size()) {
			return;
		}
		enter(minecraft, Mode.THIRD_PERSON, at);
		say(minecraft, Component.literal(cameras.get(at).name));
	}

	public static void placed(Minecraft minecraft, int at) {
		List<PlacedCamera> cameras = PlacedStore.here();
		if (at < 0 || at >= cameras.size()) {
			return;
		}
		PlacedCamera camera = cameras.get(at);
		fixed = new Pose(new Vec3(camera.x, camera.y, camera.z), camera.yaw, camera.pitch);
		enter(minecraft, Mode.PLACED, at);
		say(minecraft, Component.literal(camera.name));
	}

	/** From where the view is now. */
	public static void free(Minecraft minecraft) {
		Pose from = here(minecraft);
		settle(minecraft);
		FreeCamera.start(from.position(), from.yaw(), from.pitch());
		enter(minecraft, Mode.FREE, 0);
		say(minecraft, Component.translatable("camera_tools.camera.free"));
	}

	/** The camera stays where the view is now. */
	public static void detach(Minecraft minecraft) {
		fixed = here(minecraft);
		enter(minecraft, Mode.DETACHED, 0);
		say(minecraft, Component.translatable("camera_tools.camera.detached"));
	}

	private static void cycleThirdPerson(Minecraft minecraft) {
		int count = CameraConfig.current.thirdPerson.size();
		if (count == 0) {
			say(minecraft, Component.translatable("camera_tools.message.no_third_person"));
			return;
		}
		thirdPerson(minecraft, mode == Mode.THIRD_PERSON ? (index + 1) % count : 0);
	}

	private static void cyclePlaced(Minecraft minecraft) {
		int count = PlacedStore.here().size();
		if (count == 0) {
			say(minecraft, Component.translatable("camera_tools.message.no_placed"));
			return;
		}
		placed(minecraft, mode == Mode.PLACED ? (index + 1) % count : 0);
	}

	/** The view as a new following camera, held where it is now from the player. Its place in the list. */
	public static int registerThirdPerson(Minecraft minecraft) {
		ThirdPersonCamera camera = thirdPersonHere(minecraft);
		List<ThirdPersonCamera> cameras = CameraConfig.current.thirdPerson;
		camera.name = I18n.get("camera_tools.name.third_person", cameras.size() + 1);
		cameras.add(camera);
		CameraConfig.save();
		return cameras.size() - 1;
	}

	/** The view as a new placed camera of this world and dimension. Its place in the list. */
	public static int registerPlaced(Minecraft minecraft) {
		List<PlacedCamera> cameras = PlacedStore.here();
		PlacedCamera camera = placedHere(minecraft);
		camera.name = I18n.get("camera_tools.name.placed", cameras.size() + 1);
		cameras.add(camera);
		PlacedStore.save();
		return cameras.size() - 1;
	}

	/** The following camera that would sit where the view is now from the player. Unnamed. */
	public static ThirdPersonCamera thirdPersonHere(Minecraft minecraft) {
		return thirdPersonHere(minecraft, false);
	}

	/** The same, as a camera that looks back at the player's face or not: a front camera put there stays one. */
	public static ThirdPersonCamera thirdPersonHere(Minecraft minecraft, boolean mirrored) {
		LocalPlayer player = minecraft.player;
		Pose from = here(minecraft);
		// Of the same frame as the view, so moving does not shift it
		Pose eyes = seen != null && seenPlayer != null ? seenPlayer : new Pose(player.getEyePosition(), player.getYRot(), player.getXRot());
		Vec3 offset = from.position().subtract(eyes.position());
		return CameraMath.fromPose(offset.x, offset.y, offset.z, from.yaw(), from.pitch(), eyes.yaw(), eyes.pitch(), mirrored);
	}

	/** The placed camera that would sit where the view is now. Unnamed. */
	public static PlacedCamera placedHere(Minecraft minecraft) {
		Pose from = here(minecraft);
		Vec3 at = from.position();
		return new PlacedCamera("", at.x, at.y, at.z, from.yaw(), from.pitch());
	}

	/** The placed camera in use was moved: the view goes with it. */
	public static void placedMoved(Minecraft minecraft, int at) {
		if (mode == Mode.PLACED && index == at) {
			PlacedCamera camera = PlacedStore.here().get(at);
			fixed = new Pose(new Vec3(camera.x, camera.y, camera.z), camera.yaw, camera.pitch);
		}
	}

	/** A camera was taken out of a list or moved in it: the one in use stays the one in use, or the view goes back. */
	public static void listChanged(Minecraft minecraft, Mode of, int from, int to) {
		if (mode != of) {
			return;
		}
		if (to < 0) {
			if (index == from) {
				leave(minecraft);
			} else if (index > from) {
				index--;
			}
		} else if (index == from) {
			index = to;
		} else if (index == to) {
			index = from;
		}
	}

	/**
	 * The sneak key is about to be taken from the player, by the menu or by the free camera. Sneaking out over a
	 * block's edge, what speed is left would then slide the player off: it is stopped where it stands.
	 */
	private static void settle(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player != null && player.onGround() && player.isShiftKeyDown()) {
			player.setDeltaMovement(0, player.getDeltaMovement().y, 0);
		}
	}

	private static Pose here(Minecraft minecraft) {
		if (seen != null) {
			return seen;
		}
		LocalPlayer player = minecraft.player;
		return new Pose(player.getEyePosition(), player.getYRot(), player.getXRot());
	}

	private static void say(Minecraft minecraft, Component text) {
		GameCalls.say(minecraft, text);
	}

	/** The main camera is not where the game's first person would be. */
	private static boolean mainMoved() {
		return !CameraConfig.current.main.atEyes() || !CameraConfig.current.sneakDropIsGames();
	}

	/**
	 * The eyes lowered by the set sneak drop in place of the game's, as far into sneaking as the game's own drop is.
	 * Only standing and sneaking: swimming, sleeping and the like keep the game's.
	 */
	private static Vec3 sneaking(Entity entity, Vec3 eyes, float shownEyeHeight) {
		if (CameraConfig.current.sneakDropIsGames() || (entity.getPose() != net.minecraft.world.entity.Pose.STANDING && entity.getPose() != net.minecraft.world.entity.Pose.CROUCHING)) {
			return eyes;
		}
		float standing = entity.getEyeHeight(net.minecraft.world.entity.Pose.STANDING);
		double full = standing - entity.getEyeHeight(net.minecraft.world.entity.Pose.CROUCHING);
		if (full <= 0) {
			return eyes;
		}
		double games = standing - shownEyeHeight;
		double into = Math.max(0, Math.min(1, games / full));
		return eyes.add(0, games - CameraConfig.current.sneakDrop * into, 0);
	}

	public static Pose pose(Level world, Entity entity, Vec3 eyes, float shownEyeHeight, float partialTick) {
		switch (mode) {
			case THIRD_PERSON -> {
				List<ThirdPersonCamera> cameras = CameraConfig.current.thirdPerson;
				if (index >= cameras.size()) {
					return null;
				}
				return follow(world, entity, eyes, cameras.get(index), CameraConfig.current.thirdPersonCollides, partialTick);
			}
			case MAIN -> {
				return follow(world, entity, sneaking(entity, eyes, shownEyeHeight), CameraConfig.current.main, CameraConfig.current.mainCollides, partialTick);
			}
			case PLACED, DETACHED -> {
				return fixed;
			}
			case FREE -> {
				return new Pose(FreeCamera.position(partialTick), FreeCamera.yaw(), FreeCamera.pitch());
			}
			default -> {
				ThirdPersonCamera main = CameraConfig.current.main;
				boolean firstPerson = Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON;
				return firstPerson && mainMoved() ? follow(world, entity, sneaking(entity, eyes, shownEyeHeight), main, CameraConfig.current.mainCollides, partialTick) : null;
			}
		}
	}

	private static Pose follow(Level world, Entity entity, Vec3 eyes, ThirdPersonCamera following, boolean collides, float partialTick) {
		CameraMath.Pose at = CameraMath.pose(following, entity.getViewYRot(partialTick), entity.getViewXRot(partialTick));
		Vec3 pivot = eyes.add(at.pivotX(), at.pivotY(), at.pivotZ());
		Vec3 camera = eyes.add(at.x(), at.y(), at.z());
		if (collides) {
			// Only the camera stops at walls, not the shift: it stays beside the eyes unless a wall stands between them
			HitResult between = world.clip(new ClipContext(eyes, pivot, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
			camera = between.getType() == HitResult.Type.MISS ? clip(world, entity, pivot, camera) : clip(world, entity, eyes, camera);
		}
		return new Pose(camera, (float) at.yaw(), (float) at.pitch());
	}

	/** What the frame was drawn from, to start the next camera there. */
	public static void drawn(Pose camera, Pose player) {
		seen = camera;
		seenPlayer = player;
	}

	/** As far along the line as the blocks let the camera go. */
	private static Vec3 clip(Level world, Entity entity, Vec3 from, Vec3 to) {
		Vec3 line = to.subtract(from);
		double length = line.length();
		if (length < 1.0e-4) {
			return to;
		}
		double reach = length;
		for (int corner = 0; corner < 8; corner++) {
			Vec3 start = from.add(((corner & 1) * 2 - 1) * CLIP_MARGIN, ((corner >> 1 & 1) * 2 - 1) * CLIP_MARGIN, ((corner >> 2 & 1) * 2 - 1) * CLIP_MARGIN);
			HitResult hit = world.clip(new ClipContext(start, start.add(line), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
			// A corner already in a block, as beside a wall shifted up to: not the camera's way
			if (hit.getType() != HitResult.Type.MISS && !(hit instanceof net.minecraft.world.phys.BlockHitResult block && block.isInside())) {
				reach = Math.min(reach, hit.getLocation().distanceTo(start));
			}
		}
		return from.add(line.scale(reach / length));
	}
}

package sand.cameratools;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/**
 * This mod's keys, put among the game's own as its options load, so they show in the controls and are saved with them.
 * Without Fabric API, which this mod does not need.
 */
public final class CameraKeys {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(CameraTools.MOD_ID, "keys"));
	public static final KeyMapping MENU = new KeyMapping("key.camera_tools.menu", code("f7"), CATEGORY);
	/** The game's perspective key does this too. Named as when it was first person, so a changed key stays. */
	public static final KeyMapping MAIN = new KeyMapping("key.camera_tools.first_person", code("f6"), CATEGORY);
	public static final KeyMapping CYCLE_THIRD_PERSON = new KeyMapping("key.camera_tools.cycle_third_person", code("b"), CATEGORY);
	public static final KeyMapping CYCLE_PLACED = new KeyMapping("key.camera_tools.cycle_placed", code("n"), CATEGORY);
	public static final KeyMapping ZOOM = new KeyMapping("key.camera_tools.zoom", code("z"), CATEGORY);
	private static final List<KeyMapping> ALL = List.of(MENU, MAIN, CYCLE_THIRD_PERSON, CYCLE_PLACED, ZOOM);

	private CameraKeys() {
	}

	/**
	 * A key's number by its name. Not the game's constants: those are fixed into the jar when it is built, and the
	 * numbers are not the same in every version of the game this one jar runs on.
	 */
	private static int code(String name) {
		return InputConstants.getKey("key.keyboard." + name).getValue();
	}

	/** The game's keys with these after them, each once. */
	public static KeyMapping[] with(KeyMapping[] keys) {
		List<KeyMapping> all = new ArrayList<>(Arrays.asList(keys));
		for (KeyMapping key : ALL) {
			if (!all.contains(key)) {
				all.add(key);
			}
		}
		return all.toArray(KeyMapping[]::new);
	}
}

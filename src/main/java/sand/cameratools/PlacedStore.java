package sand.cameratools;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.level.storage.LevelResource;
import sand.cameratools.camera.PlacedCamera;

/** The placed cameras, each list its own world's and dimension's. */
public final class PlacedStore {
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("camera_tools_placed.json");

	private static Data data = new Data();

	private PlacedStore() {
	}

	static final class Data {
		/** By world, then by dimension. */
		Map<String, Map<String, List<PlacedCamera>>> worlds = new LinkedHashMap<>();
	}

	public static void load() {
		Data loaded = JsonFiles.read(PATH, Data.class);
		if (loaded == null) {
			return;
		}
		if (loaded.worlds == null) {
			loaded.worlds = new LinkedHashMap<>();
		}
		loaded.worlds.values().removeIf(world -> world == null);
		for (Map<String, List<PlacedCamera>> world : loaded.worlds.values()) {
			world.values().removeIf(list -> list == null);
			for (List<PlacedCamera> list : world.values()) {
				list.removeIf(camera -> camera == null || !camera.repair());
			}
		}
		data = loaded;
	}

	/** Lists left empty are not written. */
	public static void save() {
		for (Map<String, List<PlacedCamera>> world : data.worlds.values()) {
			world.values().removeIf(List::isEmpty);
		}
		data.worlds.values().removeIf(Map::isEmpty);
		JsonFiles.write(PATH, data);
	}

	/** The cameras of the world and dimension the player is in: changed in place, then saved. Empty outside a world. */
	public static List<PlacedCamera> here() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null) {
			return new ArrayList<>();
		}
		return data.worlds.computeIfAbsent(worldKey(minecraft), key -> new LinkedHashMap<>())
				.computeIfAbsent(minecraft.level.dimension().identifier().toString(), key -> new ArrayList<>());
	}

	/** A single-player world by its folder, a server by its address. */
	private static String worldKey(Minecraft minecraft) {
		IntegratedServer local = minecraft.getSingleplayerServer();
		if (local != null) {
			return "local:" + local.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
		}
		ServerData server = minecraft.getCurrentServer();
		return server != null ? "server:" + address(server.ip) : "unknown";
	}

	/** One server typed in two ways is one world: capitals and the usual port make no difference. */
	static String address(String ip) {
		String address = ip.strip().toLowerCase(Locale.ROOT);
		return address.endsWith(":25565") ? address.substring(0, address.length() - ":25565".length()) : address;
	}
}

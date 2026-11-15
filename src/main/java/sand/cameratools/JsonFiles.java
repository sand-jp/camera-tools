package sand.cameratools;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** This mod's files in the config folder. */
final class JsonFiles {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private JsonFiles() {
	}

	/** Null when there is no file, or when it cannot be read: it is then kept aside, not written over. */
	static <T> T read(Path path, Class<T> type) {
		if (!Files.exists(path)) {
			return null;
		}
		try {
			return GSON.fromJson(Files.readString(path), type);
		} catch (IOException | JsonParseException | IllegalStateException e) {
			Path kept = path.resolveSibling(path.getFileName() + ".broken");
			CameraTools.LOGGER.warn("Could not read {}; it is kept as {} and the defaults are used", path, kept, e);
			try {
				Files.copy(path, kept, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException copyFailed) {
				CameraTools.LOGGER.warn("Could not keep {}", path, copyFailed);
			}
			return null;
		}
	}

	static void write(Path path, Object value) {
		try {
			// Beside it first, then moved over it: a crash mid-write leaves the old file whole
			Path written = path.resolveSibling(path.getFileName() + ".tmp");
			Files.writeString(written, GSON.toJson(value));
			try {
				Files.move(written, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(written, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException | RuntimeException e) {
			// Also what the writer refuses, as a number that is not one
			CameraTools.LOGGER.warn("Could not write {}", path, e);
		}
	}
}

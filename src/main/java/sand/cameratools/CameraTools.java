package sand.cameratools;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CameraTools implements ClientModInitializer {
	public static final String MOD_ID = "camera_tools";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		CameraConfig.load();
		PlacedStore.load();
	}
}

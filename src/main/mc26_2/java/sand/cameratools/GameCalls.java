package sand.cameratools;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;

/** What the game names differently from one version to the next, for Minecraft 26.2 and later. The rest of the mod is the same. */
public final class GameCalls {
	private GameCalls() {
	}

	public static Screen screen(Minecraft minecraft) {
		return minecraft.gui.screen();
	}

	public static void setScreen(Minecraft minecraft, Screen screen) {
		minecraft.gui.setScreen(screen);
	}

	/** A line above the hotbar. */
	public static void say(Minecraft minecraft, Component text) {
		minecraft.gui.hud.setOverlayMessage(text, false);
	}

	/** Inside a block: everything is drawn, not only what that space can see. */
	public static void seeThrough(CameraRenderState state) {
		state.smartCull = false;
	}
}

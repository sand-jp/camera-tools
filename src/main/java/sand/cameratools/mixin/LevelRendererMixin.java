package sand.cameratools.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sand.cameratools.CameraState;

/**
 * Minecraft 26.1 only: there the level renderer asks whether the player is a spectator, to draw everything when the
 * camera is inside a block. This mod's cameras count as one. Later versions decide it in the camera's state, and have
 * no such call: nothing is required, so this does nothing there.
 */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
	@ModifyExpressionValue(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"), require = 0)
	private boolean cameraTools$seeThrough(boolean spectator) {
		return spectator || CameraState.custom();
	}
}

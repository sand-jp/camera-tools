package sand.cameratools.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sand.cameratools.CameraState;
import sand.cameratools.client.CameraHud;

/** The crosshair also in third person, while aiming along the camera's line; the camera's place in a corner. */
@Mixin(Hud.class)
abstract class HudMixin {
	@ModifyExpressionValue(method = "extractCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
	private boolean cameraTools$crosshair(boolean firstPerson) {
		return firstPerson || CameraState.aimsFromCamera();
	}

	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void cameraTools$position(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo info) {
		CameraHud.extract(graphics);
	}
}

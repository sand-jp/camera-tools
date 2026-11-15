package sand.cameratools.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sand.cameratools.CameraState;
import sand.cameratools.FreeCamera;
import sand.cameratools.Zoom;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
	/** The mouse turns the free camera in place of the player, and turns less while zoomed in. */
	@WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
	private void cameraTools$turn(LocalPlayer player, double x, double y, Operation<Void> turn) {
		double scale = Zoom.mouseScale();
		if (CameraState.free()) {
			FreeCamera.turn(x * scale, y * scale);
		} else {
			turn.call(player, x * scale, y * scale);
		}
	}

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void cameraTools$zoomWheel(long window, double x, double y, CallbackInfo info) {
		if (Zoom.scroll(y)) {
			info.cancel();
		}
	}
}

package sand.cameratools.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sand.cameratools.CameraState;

/** With the free camera the clicks would land where the player looks, unseen: they do nothing. */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void cameraTools$tick(CallbackInfo info) {
		CameraState.tick((Minecraft) (Object) this);
	}

	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void cameraTools$noAttack(CallbackInfoReturnable<Boolean> info) {
		if (CameraState.free()) {
			info.setReturnValue(false);
		}
	}

	@Inject(method = {"startUseItem", "pickBlockOrEntity"}, at = @At("HEAD"), cancellable = true)
	private void cameraTools$noUse(CallbackInfo info) {
		if (CameraState.free()) {
			info.cancel();
		}
	}

	/** As with the button let go, so a block being broken is let go too. */
	@ModifyVariable(method = "continueAttack", at = @At("HEAD"), argsOnly = true)
	private boolean cameraTools$noMining(boolean down) {
		return down && !CameraState.free();
	}
}

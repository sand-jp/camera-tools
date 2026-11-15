package sand.cameratools.mixin;

import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sand.cameratools.CameraState;
import sand.cameratools.FreeCamera;

@Mixin(KeyboardInput.class)
abstract class KeyboardInputMixin extends ClientInput {
	/** The movement keys go to the free camera, and the player gets none. */
	@Inject(method = "tick", at = @At("TAIL"))
	private void cameraTools$toCamera(CallbackInfo info) {
		if (CameraState.free()) {
			FreeCamera.take(keyPresses);
			keyPresses = Input.EMPTY;
			moveVector = Vec2.ZERO;
		}
	}
}

package sand.cameratools.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sand.cameratools.CameraConfig;
import sand.cameratools.CameraState;

/** Where sounds are heard from: the camera, as the game does, or by a setting the character it has left behind. */
@Mixin(SoundEngine.class)
abstract class SoundEngineMixin {
	@WrapOperation(method = "updateSource", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;position()Lnet/minecraft/world/phys/Vec3;"))
	private Vec3 cameraTools$ears(Camera camera, Operation<Vec3> original) {
		if (CameraState.custom() && !CameraConfig.current.soundAtCamera && camera.entity() != null) {
			return camera.entity().getEyePosition();
		}
		return original.call(camera);
	}
}

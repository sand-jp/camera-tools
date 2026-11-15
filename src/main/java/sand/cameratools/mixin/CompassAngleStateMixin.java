package sand.cameratools.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngleState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sand.cameratools.CameraState;

/**
 * The player's own compasses point as seen from this mod's camera: the needle is read on the screen, which looks from
 * there. Compasses held by others or in frames are left alone.
 */
@Mixin(CompassAngleState.class)
abstract class CompassAngleStateMixin {
	private static CameraState.Pose cameraTools$view(ItemOwner owner) {
		if (!CameraState.custom() || !(owner.asLivingEntity() instanceof Player player) || !player.isLocalPlayer()) {
			return null;
		}
		return CameraState.seen();
	}

	@WrapOperation(method = "getRotationTowardsCompassTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/item/properties/numeric/CompassAngleState;getWrappedVisualRotationY(Lnet/minecraft/world/entity/ItemOwner;)F"))
	private float cameraTools$yaw(ItemOwner owner, Operation<Float> original) {
		CameraState.Pose view = cameraTools$view(owner);
		return view == null ? original.call(owner) : Mth.positiveModulo(view.yaw() / 360.0F, 1.0F);
	}

	@WrapOperation(method = "getRotationTowardsCompassTarget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/item/properties/numeric/CompassAngleState;getAngleFromEntityToPos(Lnet/minecraft/world/entity/ItemOwner;Lnet/minecraft/core/BlockPos;)D"))
	private double cameraTools$angle(ItemOwner owner, BlockPos target, Operation<Double> original) {
		CameraState.Pose view = cameraTools$view(owner);
		if (view == null) {
			return original.call(owner, target);
		}
		Vec3 to = Vec3.atCenterOf(target);
		return Math.atan2(to.z() - view.position().z(), to.x() - view.position().x()) / (Math.PI * 2);
	}
}

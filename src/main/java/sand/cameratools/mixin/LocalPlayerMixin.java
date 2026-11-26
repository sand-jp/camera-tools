package sand.cameratools.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sand.cameratools.Aim;

/** What is aimed at, along the camera's line when that is set. After the game's own, so other mods' changes still run. */
@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
	@ModifyReturnValue(method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;", at = @At("RETURN"))
	private static HitResult cameraTools$aim(HitResult original, @Local(argsOnly = true) Entity entity, @Local(argsOnly = true, ordinal = 0) double blockRange,
			@Local(argsOnly = true, ordinal = 1) double entityRange, @Local(argsOnly = true) float partialTick) {
		HitResult hit = Aim.pick(entity, blockRange, entityRange, partialTick);
		return hit != null ? hit : original;
	}
}

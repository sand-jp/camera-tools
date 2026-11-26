package sand.cameratools.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sand.cameratools.CameraState;
import sand.cameratools.GameCalls;
import sand.cameratools.Zoom;

@Mixin(Camera.class)
abstract class CameraMixin {
	@Shadow
	private Level level;
	@Shadow
	private Entity entity;
	@Shadow
	private Vec3 position;
	@Shadow
	@Final
	private BlockPos.MutableBlockPos blockPosition;
	@Shadow
	private float xRot;
	@Shadow
	private float yRot;
	@Shadow
	private float eyeHeight;
	@Shadow
	private float eyeHeightOld;
	/** Where the game had the camera at the eyes, before it moved it back for third person. */
	@Unique
	private Vec3 cameraTools$eyes;

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	protected abstract void setPosition(Vec3 position);

	/** The eyes as the game worked them out, riding or not: nothing of that is done again here. */
	@WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;move(FFF)V"))
	private void cameraTools$eyes(Camera camera, float forward, float up, float left, Operation<Void> original) {
		cameraTools$eyes = position;
		original.call(camera, forward, up, left);
	}

	/** After the game put the camera at its own spot: this mod's camera in its place. */
	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void cameraTools$place(float partialTick, CallbackInfo info) {
		// In first person the camera was not moved back: it is at the eyes
		Vec3 eyes = cameraTools$eyes != null ? cameraTools$eyes : position;
		cameraTools$eyes = null;
		// Also in the game's first person, when the main camera is shifted or turned
		CameraState.Pose pose = CameraState.pose(level, entity, eyes, eyeHeightOld + (eyeHeight - eyeHeightOld) * partialTick, partialTick);
		if (pose != null) {
			setRotation(pose.yaw(), pose.pitch());
			setPosition(pose.position());
		}
		CameraState.drawn(new CameraState.Pose(position, yRot, xRot), new CameraState.Pose(eyes, entity.getViewYRot(partialTick), entity.getViewXRot(partialTick)));
	}

	/** Changed in passing, not returned early: another mod's zoom on the same value still runs. */
	@ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
	private float cameraTools$zoom(float fov) {
		return Zoom.apply(fov);
	}

	/**
	 * Inside a block the game draws only what that space can see: all of it instead, as for a spectator. The state is
	 * taken by its type, as the method's other argument is not the same in every version of the game.
	 */
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void cameraTools$seeThrough(CallbackInfo info, @Local(argsOnly = true) CameraRenderState state) {
		if (CameraState.custom() && level != null && level.getBlockState(blockPosition).isSolidRender()) {
			GameCalls.seeThrough(state);
		}
	}
}

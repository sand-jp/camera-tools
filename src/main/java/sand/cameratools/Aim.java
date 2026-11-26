package sand.cameratools;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * What the player aims at, along the camera's line instead of from the eyes. Seen as first person, the line starts at
 * the camera. Seen as third person, it starts where it passes nearest the character. Either way it is as long as the
 * player's reach.
 */
public final class Aim {
	private Aim() {
	}

	/** The line, or null for the game's own from the eyes. */
	public record Line(Vec3 from, Vec3 direction) {
	}

	/** Null leaves it to the game. */
	public static HitResult pick(Entity entity, double blockRange, double entityRange, float partialTick) {
		Minecraft minecraft = Minecraft.getInstance();
		if (entity != minecraft.player) {
			return null;
		}
		Line line = CameraState.aim(minecraft, entity.getEyePosition(partialTick));
		if (line == null) {
			return null;
		}
		Vec3 from = line.from();
		Vec3 direction = line.direction();
		double range = Math.max(blockRange, entityRange);
		Vec3 to = from.add(direction.scale(range));
		HitResult block = entity.level().clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, entity));
		double reach = block.getType() != HitResult.Type.MISS ? block.getLocation().distanceTo(from) : range;
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(entity, from, from.add(direction.scale(reach)), new AABB(from, to).inflate(1),
				EntitySelector.CAN_BE_PICKED, reach * reach);
		if (hit != null && hit.getLocation().distanceTo(from) <= entityRange) {
			return hit;
		}
		if (block.getType() != HitResult.Type.MISS && reach <= blockRange) {
			return block;
		}
		return BlockHitResult.miss(to, Direction.getApproximateNearest(direction), BlockPos.containing(to));
	}
}

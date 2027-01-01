package com.bocha.expandedcogs.mixin;

import com.bocha.expandedcogs.client.CogTextures;
import com.bocha.expandedcogs.cog.CogMaterials;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TerrainParticle.class)
public abstract class TerrainParticleMixin extends TextureSheetParticle {
	private TerrainParticleMixin(ClientLevel level, double x, double y, double z) {
		super(level, x, y, z);
	}

	@Inject(method = "updateSprite", at = @At("RETURN"))
	private void expanded_cogs$useMaterial(BlockState state, @Nullable BlockPos pos, CallbackInfoReturnable<TerrainParticle> cir) {
		if (!CogMaterials.isCogwheel(state)) {
			return;
		}
		BlockPos cog = pos == null ? expanded_cogs$findCog(state) : pos;
		Item material = cog == null ? null : CogMaterials.get(level.getBlockEntity(cog));
		if (material != null) {
			setSprite(CogTextures.getSprite(material));
		}
	}

	// server particles don't say which block they're from, use the closest match
	@Unique
	@Nullable
	private BlockPos expanded_cogs$findCog(BlockState state) {
		Vec3 here = new Vec3(x, y, z);
		BlockPos closest = null;
		double closestDistance = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(x - 0.5, y - 0.5, z - 0.5), BlockPos.containing(x + 0.5, y + 0.5, z + 0.5))) {
			if (level.getBlockState(pos) != state) {
				continue;
			}
			double distance = state.getShape(level, pos).closestPointTo(here.subtract(Vec3.atLowerCornerOf(pos)))
					.map(point -> point.add(Vec3.atLowerCornerOf(pos)).distanceToSqr(here)).orElse(Double.MAX_VALUE);
			if (distance < closestDistance) {
				closest = pos.immutable();
				closestDistance = distance;
			}
		}
		return closest;
	}
}

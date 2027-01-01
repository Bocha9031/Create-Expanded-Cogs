package com.bocha.expandedcogs.mixin;

import com.bocha.expandedcogs.block.HalfShaftCogwheelBlock;
import com.bocha.expandedcogs.cog.CogMaterials;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(KineticBlockEntity.class)
public class KineticBlockEntityMixin {
	@WrapMethod(method = "switchToBlockState")
	private static void expanded_cogs$keepLook(Level world, BlockPos pos, BlockState state, Operation<Void> original) {
		if (world.isClientSide) {
			original.call(world, pos, state);
			return;
		}
		Item material = CogMaterials.get(world.getBlockEntity(pos));
		BlockState bracket = expanded_cogs$takeBracket(world, pos, state);
		boolean betweenCogwheels = CogMaterials.isCogwheel(world.getBlockState(pos)) && CogMaterials.isCogwheel(state);
		original.call(world, pos, state);

		BlockEntity after = world.getBlockEntity(pos);
		if (material != null && CogMaterials.canHaveMaterial(after) && CogMaterials.get(after) == null) {
			CogMaterials.set((KineticBlockEntity) after, material);
		}
		if (bracket != null) {
			BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE).applyBracket(bracket);
		}
		if (betweenCogwheels && after instanceof KineticBlockEntity cogwheel && cogwheel.needsSpeedUpdate()) {
			// reconnect now, otherwise everything it turns stops for a tick
			cogwheel.attachKinetics();
		}
	}

	@Unique
	@Nullable
	private static BlockState expanded_cogs$takeBracket(Level world, BlockPos pos, BlockState state) {
		BlockState before = world.getBlockState(pos);
		if (before.is(state.getBlock()) || !expanded_cogs$hasShaft(before) || !expanded_cogs$hasShaft(state)) {
			return null;
		}
		BracketedBlockEntityBehaviour behaviour = BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);
		if (behaviour == null || !behaviour.isBracketPresent()) {
			return null;
		}
		BlockState bracket = behaviour.getBracket();
		((BracketedBlockEntityBehaviourAccessor) behaviour).expanded_cogs$setBracket(null);
		return bracket;
	}

	@Unique
	private static boolean expanded_cogs$hasShaft(BlockState state) {
		return state.getBlock() instanceof HalfShaftCogwheelBlock || AllBlocks.COGWHEEL.has(state) || AllBlocks.LARGE_COGWHEEL.has(state);
	}
}

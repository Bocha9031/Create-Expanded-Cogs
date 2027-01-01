package com.bocha.expandedcogs.mixin;

import com.bocha.expandedcogs.cog.CogMaterials;
import com.bocha.expandedcogs.init.ExpandedCogsAttachments;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
	// block entity data arrives after the block, copy it over so it doesn't flicker
	@WrapMethod(method = "setServerVerifiedBlockState")
	private void expanded_cogs$keepLook(BlockPos pos, BlockState state, int flags, Operation<Void> original) {
		ClientLevel self = (ClientLevel) (Object) this;
		Item material = CogMaterials.get(self.getBlockEntity(pos));
		float speed = CogMaterials.isCogwheel(self.getBlockState(pos)) && self.getBlockEntity(pos) instanceof KineticBlockEntity cogwheel ? cogwheel.getTheoreticalSpeed() : 0;
		BracketedBlockEntityBehaviour before = expanded_cogs$getBracket(self, pos);
		BlockState bracket = before == null ? null : before.getBracket();
		original.call(pos, state, flags);
		if (speed != 0 && CogMaterials.isCogwheel(state) && self.getBlockEntity(pos) instanceof KineticBlockEntity cogwheel && cogwheel.getTheoreticalSpeed() == 0) {
			cogwheel.setSpeed(speed);
		}

		if (material != null) {
			BlockEntity after = self.getBlockEntity(pos);
			if (CogMaterials.canHaveMaterial(after) && CogMaterials.get(after) == null) {
				after.setData(ExpandedCogsAttachments.COG_MATERIAL, material);
			}
		}
		if (bracket != null) {
			BracketedBlockEntityBehaviour after = expanded_cogs$getBracket(self, pos);
			if (after != null && after != before && after.canHaveBracket() && !after.isBracketPresent()) {
				((BracketedBlockEntityBehaviourAccessor) after).expanded_cogs$setBracket(bracket);
			}
		}
	}

	@Unique
	@Nullable
	private static BracketedBlockEntityBehaviour expanded_cogs$getBracket(ClientLevel level, BlockPos pos) {
		return CogMaterials.isCogwheel(level.getBlockState(pos))
				? BlockEntityBehaviour.get(level, pos, BracketedBlockEntityBehaviour.TYPE) : null;
	}
}

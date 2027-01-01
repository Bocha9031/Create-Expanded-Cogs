package com.bocha.expandedcogs.mixin;

import com.bocha.expandedcogs.client.CogTextures;
import com.bocha.expandedcogs.cog.CogMaterials;
import com.bocha.expandedcogs.init.ExpandedCogsAttachments;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(KineticBlockEntity.class)
public class KineticBlockEntityClientMixin {
	@WrapMethod(method = "read")
	private void expanded_cogs$redraw(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, Operation<Void> original) {
		BlockEntity self = (BlockEntity) (Object) this;
		Item before = CogMaterials.get(self);
		if (clientPacket && before != null && !tag.getCompound(AttachmentHolder.ATTACHMENTS_NBT_KEY)
				.contains(ExpandedCogsAttachments.COG_MATERIAL.getId().toString())) {
			// missing data doesn't clear the old value by itself
			self.removeData(ExpandedCogsAttachments.COG_MATERIAL);
		}
		BracketedBlockEntityBehaviour bracketed = clientPacket && !tag.contains("Bracket") && CogMaterials.isCogwheel(self.getBlockState())
				? BlockEntityBehaviour.get(self, BracketedBlockEntityBehaviour.TYPE) : null;
		if (bracketed != null && bracketed.isBracketPresent()) {
			((BracketedBlockEntityBehaviourAccessor) bracketed).expanded_cogs$setBracket(null);
			if (self.getLevel() != null) {
				self.getLevel().sendBlockUpdated(self.getBlockPos(), self.getBlockState(), self.getBlockState(), Block.UPDATE_IMMEDIATE);
			}
		}
		original.call(tag, registries, clientPacket);
		Item after = CogMaterials.get(self);
		if (before == after || !RenderSystem.isOnRenderThread()) {
			return;
		}
		if (after != null) {
			CogTextures.prepare(after, ICogWheel.isLargeCog(self.getBlockState()));
		}
		VisualizationManager manager = self.getLevel() == null ? null : VisualizationManager.get(self.getLevel());
		if (manager != null) {
			manager.blockEntities().queueRemove(self);
			manager.blockEntities().queueAdd(self);
		}
	}
}

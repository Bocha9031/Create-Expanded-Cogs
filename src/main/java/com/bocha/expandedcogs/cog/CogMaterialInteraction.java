package com.bocha.expandedcogs.cog;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class CogMaterialInteraction {
	private static final boolean OTHER_MATERIALS = ModList.get().isLoaded("bits_n_bobs");

	private CogMaterialInteraction() {
	}

	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		ItemStack stack = event.getItemStack();
		if (player.isShiftKeyDown() || player.isSpectator() || !player.mayBuild() || !CogMaterials.isMaterial(stack)) {
			return;
		}
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockEntity blockEntity = level.getBlockEntity(pos);
		if (!CogMaterials.canHaveMaterial(blockEntity)) {
			return;
		}

		// also when it's already this material, or holding the button places the planks
		event.setCanceled(true);
		Item material = stack.getItem();
		Item previous = CogMaterials.get(blockEntity);
		if (material == previous || previous == null && material == Items.SPRUCE_PLANKS && !OTHER_MATERIALS) {
			event.setCancellationResult(InteractionResult.CONSUME);
			return;
		}
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
		if (level.isClientSide || !Protection.canBuild(level, pos, player)) {
			return;
		}

		CogMaterials.set((KineticBlockEntity) blockEntity, material);
		Block source = CogMaterials.getSourceBlock(material);
		level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos,
				Block.getId(source == null ? blockEntity.getBlockState() : source.defaultBlockState()));
	}
}

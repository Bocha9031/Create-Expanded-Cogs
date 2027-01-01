package com.bocha.expandedcogs.mixin;

import com.bocha.expandedcogs.cog.CogMaterials;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.CogwheelBlockItem;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CogwheelBlockItem.class)
public class CogwheelBlockItemMixin {
	@WrapOperation(method = "onItemUseFirst", at = @At(value = "INVOKE", target = "Lnet/createmod/catnip/placement/PlacementOffset;placeInWorld(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/BlockItem;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/ItemInteractionResult;"))
	private ItemInteractionResult expanded_cogs$keepMaterial(PlacementOffset offset, Level level, BlockItem item, Player player,
			InteractionHand hand, BlockHitResult ray, Operation<ItemInteractionResult> original) {
		// before the item is used up
		Item material = level.isClientSide ? null : CogMaterials.get(player.getItemInHand(hand));
		ItemInteractionResult result = original.call(offset, level, item, player, hand, ray);
		if (material != null && result.consumesAction()) {
			BlockEntity placed = level.getBlockEntity(offset.getBlockPos());
			if (CogMaterials.canHaveMaterial(placed)) {
				CogMaterials.set((KineticBlockEntity) placed, material);
			}
		}
		return result;
	}
}

package com.bocha.expandedcogs.cog;

import com.bocha.expandedcogs.block.HalfShaftCogwheelBlock;
import com.bocha.expandedcogs.block.ShaftlessCogwheelBlock;
import com.bocha.expandedcogs.init.ExpandedCogsAttachments;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.common.Tags;

import org.jetbrains.annotations.Nullable;

public final class CogMaterials {
	private static final String INGOTS = "ingots/";
	private static final String STORAGE_BLOCKS = "storage_blocks/";

	private CogMaterials() {
	}

	public static boolean isMaterial(ItemStack stack) {
		return stack.is(ItemTags.PLANKS) || stack.is(Tags.Items.INGOTS);
	}

	// not instanceof, other mods (Copycats+) extend Create's cogwheel
	public static boolean isCogwheel(BlockState state) {
		Block block = state.getBlock();
		return AllBlocks.COGWHEEL.has(state) || AllBlocks.LARGE_COGWHEEL.has(state)
				|| block instanceof HalfShaftCogwheelBlock || block instanceof ShaftlessCogwheelBlock;
	}

	public static boolean canHaveMaterial(@Nullable BlockEntity blockEntity) {
		if (!(blockEntity instanceof SimpleKineticBlockEntity)) {
			return false;
		}
		BlockState state = blockEntity.getBlockState();
		Block block = state.getBlock();
		return isCogwheel(state) || block instanceof EncasedCogwheelBlock
				&& (EncasingRegistry.getVariants(AllBlocks.COGWHEEL.get()).contains(block) || EncasingRegistry.getVariants(AllBlocks.LARGE_COGWHEEL.get()).contains(block));
	}

	@Nullable
	public static Item get(@Nullable BlockEntity blockEntity) {
		if (blockEntity == null || !blockEntity.hasData(ExpandedCogsAttachments.COG_MATERIAL)) {
			return null;
		}
		Item material = blockEntity.getData(ExpandedCogsAttachments.COG_MATERIAL);
		return material == Items.AIR ? null : material;
	}

	@Nullable
	public static Item get(ItemStack stack) {
		String id = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag()
				.getCompound(AttachmentHolder.ATTACHMENTS_NBT_KEY).getString(ExpandedCogsAttachments.COG_MATERIAL.getId().toString());
		Item material = id.isEmpty() ? Items.AIR : BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id));
		return material == Items.AIR ? null : material;
	}

	public static void set(ItemStack stack, Item material) {
		CompoundTag attachments = new CompoundTag();
		attachments.putString(ExpandedCogsAttachments.COG_MATERIAL.getId().toString(), BuiltInRegistries.ITEM.getKey(material).toString());
		CompoundTag data = new CompoundTag();
		data.put(AttachmentHolder.ATTACHMENTS_NBT_KEY, attachments);
		stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(data));
	}

	public static void set(KineticBlockEntity blockEntity, Item material) {
		blockEntity.setData(ExpandedCogsAttachments.COG_MATERIAL, material);
		blockEntity.notifyUpdate();
	}

	// c:ingots/iron -> c:storage_blocks/iron, or by name if the ingot has no tag (andesite alloy)
	@Nullable
	public static Block getSourceBlock(Item material) {
		if (material instanceof BlockItem blockItem) {
			return blockItem.getBlock();
		}
		Holder<Item> holder = BuiltInRegistries.ITEM.wrapAsHolder(material);
		ResourceLocation id = BuiltInRegistries.ITEM.getKey(material);
		return holder.tags()
				.map(TagKey::location)
				.filter(tag -> tag.getNamespace().equals("c") && tag.getPath().startsWith(INGOTS))
				.map(tag -> getStorageBlock(tag.getPath().substring(INGOTS.length()), id.getNamespace()))
				.filter(block -> block != null)
				.findFirst().orElseGet(() -> getStorageBlock(id.getPath().replace("_ingot", ""), id.getNamespace()));
	}

	@Nullable
	private static Block getStorageBlock(String metal, String namespace) {
		TagKey<Block> tag = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", STORAGE_BLOCKS + metal));
		Block first = null;
		for (Holder<Block> block : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
			if (BuiltInRegistries.BLOCK.getKey(block.value()).getNamespace().equals(namespace)) {
				return block.value();
			}
			if (first == null) {
				first = block.value();
			}
		}
		return first;
	}
}

package com.bocha.expandedcogs.init;

import com.bocha.expandedcogs.ExpandedCogsMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ExpandedCogsAttachments {
	public static final DeferredRegister<AttachmentType<?>> REGISTRY =
			DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ExpandedCogsMod.MODID);

	public static final DeferredHolder<AttachmentType<?>, AttachmentType<Item>> COG_MATERIAL = REGISTRY.register("cog_material",
			() -> AttachmentType.builder(() -> Items.AIR).serialize(BuiltInRegistries.ITEM.byNameCodec()).build());

	private ExpandedCogsAttachments() {
	}
}

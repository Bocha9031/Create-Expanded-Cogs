package com.bocha.expandedcogs;

import com.bocha.expandedcogs.cog.CogMaterialInteraction;
import com.bocha.expandedcogs.cog.ShaftRemoval;
import com.bocha.expandedcogs.init.ExpandedCogsAttachments;
import com.bocha.expandedcogs.init.ExpandedCogsBlockEntities;
import com.bocha.expandedcogs.init.ExpandedCogsBlocks;
import com.bocha.expandedcogs.init.ExpandedCogsCreativeTabs;
import com.bocha.expandedcogs.init.ExpandedCogsItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(ExpandedCogsMod.MODID)
public class ExpandedCogsMod {
	public static final String MODID = "expanded_cogs";

	public ExpandedCogsMod(IEventBus modEventBus) {
		ExpandedCogsBlocks.REGISTRY.register(modEventBus);
		ExpandedCogsItems.REGISTRY.register(modEventBus);
		ExpandedCogsBlockEntities.REGISTRY.register(modEventBus);
		ExpandedCogsAttachments.REGISTRY.register(modEventBus);
		ExpandedCogsCreativeTabs.REGISTRY.register(modEventBus);

		// before Create Encased, which swaps Create's cogwheels for its own when using planks
		NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, CogMaterialInteraction::onRightClickBlock);
		NeoForge.EVENT_BUS.addListener(ShaftRemoval::onRightClickBlock);
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MODID, path);
	}
}

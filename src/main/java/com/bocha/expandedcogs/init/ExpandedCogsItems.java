package com.bocha.expandedcogs.init;

import com.bocha.expandedcogs.ExpandedCogsMod;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.CogwheelBlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ExpandedCogsItems {
	public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(ExpandedCogsMod.MODID);

	public static final DeferredItem<CogwheelBlockItem> HALF_SHAFT_COGWHEEL = register(ExpandedCogsBlocks.HALF_SHAFT_COGWHEEL);
	public static final DeferredItem<CogwheelBlockItem> LARGE_HALF_SHAFT_COGWHEEL = register(ExpandedCogsBlocks.LARGE_HALF_SHAFT_COGWHEEL);
	public static final DeferredItem<CogwheelBlockItem> SHAFTLESS_COGWHEEL = register(ExpandedCogsBlocks.SHAFTLESS_COGWHEEL);
	public static final DeferredItem<CogwheelBlockItem> LARGE_SHAFTLESS_COGWHEEL = register(ExpandedCogsBlocks.LARGE_SHAFTLESS_COGWHEEL);

	private static DeferredItem<CogwheelBlockItem> register(DeferredBlock<? extends CogWheelBlock> block) {
		return REGISTRY.register(block.getId().getPath(), () -> new CogwheelBlockItem(block.get(), new Item.Properties()));
	}

	private ExpandedCogsItems() {
	}
}

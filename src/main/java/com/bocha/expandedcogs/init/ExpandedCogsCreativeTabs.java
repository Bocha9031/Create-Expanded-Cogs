package com.bocha.expandedcogs.init;

import com.bocha.expandedcogs.ExpandedCogsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ExpandedCogsCreativeTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExpandedCogsMod.MODID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXPANDED_COGS = REGISTRY.register("expanded_cogs",
			() -> CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.expanded_cogs"))
					.icon(() -> new ItemStack(ExpandedCogsItems.LARGE_SHAFTLESS_COGWHEEL.get()))
					.displayItems((parameters, output) -> {
						output.accept(ExpandedCogsItems.HALF_SHAFT_COGWHEEL);
						output.accept(ExpandedCogsItems.LARGE_HALF_SHAFT_COGWHEEL);
						output.accept(ExpandedCogsItems.SHAFTLESS_COGWHEEL);
						output.accept(ExpandedCogsItems.LARGE_SHAFTLESS_COGWHEEL);
					}).build());

	private ExpandedCogsCreativeTabs() {
	}
}

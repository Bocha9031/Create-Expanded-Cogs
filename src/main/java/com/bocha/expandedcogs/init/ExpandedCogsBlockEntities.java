package com.bocha.expandedcogs.init;

import com.bocha.expandedcogs.ExpandedCogsMod;
import com.bocha.expandedcogs.block.CogwheelBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ExpandedCogsBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ExpandedCogsMod.MODID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CogwheelBlockEntity>> COGWHEEL =
			register("cogwheel", ExpandedCogsBlocks.HALF_SHAFT_COGWHEEL, ExpandedCogsBlocks.SHAFTLESS_COGWHEEL);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CogwheelBlockEntity>> LARGE_COGWHEEL =
			register("large_cogwheel", ExpandedCogsBlocks.LARGE_HALF_SHAFT_COGWHEEL, ExpandedCogsBlocks.LARGE_SHAFTLESS_COGWHEEL);

	private static DeferredHolder<BlockEntityType<?>, BlockEntityType<CogwheelBlockEntity>> register(
			String name, Supplier<? extends Block> halfShaft, Supplier<? extends Block> shaftless) {
		return REGISTRY.register(name, () -> BlockEntityType.Builder.of(CogwheelBlockEntity::new, halfShaft.get(), shaftless.get()).build(null));
	}

	private ExpandedCogsBlockEntities() {
	}
}

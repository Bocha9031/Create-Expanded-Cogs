package com.bocha.expandedcogs.init;

import com.bocha.expandedcogs.ExpandedCogsMod;
import com.bocha.expandedcogs.block.HalfShaftCogwheelBlock;
import com.bocha.expandedcogs.block.ShaftlessCogwheelBlock;
import com.simibubi.create.AllBlocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ExpandedCogsBlocks {
	public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(ExpandedCogsMod.MODID);

	public static final DeferredBlock<HalfShaftCogwheelBlock> HALF_SHAFT_COGWHEEL =
			REGISTRY.register("half_shaft_cogwheel", () -> new HalfShaftCogwheelBlock(false, likeCreates()));

	public static final DeferredBlock<HalfShaftCogwheelBlock> LARGE_HALF_SHAFT_COGWHEEL =
			REGISTRY.register("large_half_shaft_cogwheel", () -> new HalfShaftCogwheelBlock(true, likeCreates()));

	public static final DeferredBlock<ShaftlessCogwheelBlock> SHAFTLESS_COGWHEEL =
			REGISTRY.register("shaftless_cogwheel", () -> new ShaftlessCogwheelBlock(false, likeCreates()));

	public static final DeferredBlock<ShaftlessCogwheelBlock> LARGE_SHAFTLESS_COGWHEEL =
			REGISTRY.register("large_shaftless_cogwheel", () -> new ShaftlessCogwheelBlock(true, likeCreates()));

	private static BlockBehaviour.Properties likeCreates() {
		return BlockBehaviour.Properties.ofFullCopy(AllBlocks.COGWHEEL.get());
	}

	private ExpandedCogsBlocks() {
	}
}

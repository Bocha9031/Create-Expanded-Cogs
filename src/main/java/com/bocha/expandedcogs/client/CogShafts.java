package com.bocha.expandedcogs.client;

import com.bocha.expandedcogs.ExpandedCogsMod;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;

public final class CogShafts {
	private static final PartialModel TOP = PartialModel.of(ExpandedCogsMod.id("block/half_shaft"));
	private static final PartialModel BOTTOM = PartialModel.of(ExpandedCogsMod.id("block/half_shaft_bottom"));

	private CogShafts() {
	}

	// call before models load
	public static void register() {
	}

	public static PartialModel get(Direction side) {
		return side.getAxisDirection() == AxisDirection.POSITIVE ? TOP : BOTTOM;
	}

	public static SuperByteBuffer getBuffer(BlockState state, Direction side) {
		return CachedBuffers.partialFacingVertical(get(side), state, Direction.get(AxisDirection.POSITIVE, state.getValue(CogWheelBlock.AXIS)));
	}
}

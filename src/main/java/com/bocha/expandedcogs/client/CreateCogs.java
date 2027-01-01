package com.bocha.expandedcogs.client;

import com.simibubi.create.Create;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;

// not from AllPartialModels, Bits 'n' Bobs swaps those
public final class CreateCogs {
	private static final PartialModel WHEEL = PartialModel.of(Create.asResource("block/cogwheel_shaftless"));
	private static final PartialModel LARGE_WHEEL = PartialModel.of(Create.asResource("block/large_cogwheel_shaftless"));
	private static final PartialModel COGWHEEL = PartialModel.of(Create.asResource("block/cogwheel"));
	private static final PartialModel LARGE_COGWHEEL = PartialModel.of(Create.asResource("block/large_cogwheel"));

	private CreateCogs() {
	}

	// call before models load
	public static void register() {
	}

	public static PartialModel getWheel(boolean large) {
		return large ? LARGE_WHEEL : WHEEL;
	}

	public static PartialModel getWithShaft(boolean large) {
		return large ? LARGE_COGWHEEL : COGWHEEL;
	}
}

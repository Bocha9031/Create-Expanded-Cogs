package com.bocha.expandedcogs.client;

import com.bocha.expandedcogs.block.HalfShaftCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockModel;
import net.createmod.ponder.render.VirtualRenderHelper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class HalfShaftCogwheelModel extends BracketedKineticBlockModel {
	public HalfShaftCogwheelModel(BakedModel original) {
		super(original);
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
		List<BakedQuad> quads = super.getQuads(state, side, rand, data, renderType);
		if (state == null || quads.isEmpty() || VirtualRenderHelper.isVirtual(data)) {
			return quads;
		}
		Direction shaft = HalfShaftCogwheelBlock.getShaftSide(state);
		return quads.stream().filter(quad -> isOnSide(quad, shaft)).toList();
	}

	private static boolean isOnSide(BakedQuad quad, Direction side) {
		int[] vertices = quad.getVertices();
		int size = vertices.length / 4;
		float sum = 0;
		for (int vertex = 0; vertex < 4; vertex++) {
			sum += Float.intBitsToFloat(vertices[vertex * size + side.getAxis().ordinal()]);
		}
		return sum / 4 > 0.5f == (side.getAxisDirection() == AxisDirection.POSITIVE);
	}
}

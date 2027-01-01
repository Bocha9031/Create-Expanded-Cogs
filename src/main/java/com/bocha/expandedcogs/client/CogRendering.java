package com.bocha.expandedcogs.client;

import com.bocha.expandedcogs.block.HalfShaftCogwheelBlock;
import com.bocha.expandedcogs.cog.CogMaterials;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

public final class CogRendering {
	private static final SpriteShiftEntry SMALL = new OwnTexture(false);
	private static final SpriteShiftEntry LARGE = new OwnTexture(true);

	private CogRendering() {
	}

	public static boolean render(SimpleKineticBlockEntity be, PoseStack ms, MultiBufferSource buffer, int light) {
		Item material = CogMaterials.get(be);
		if (material == null || VisualizationManager.supportsVisualization(be.getLevel())) {
			return false;
		}
		BlockState state = be.getBlockState();
		boolean large = ICogWheel.isLargeCog(state);
		Axis axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
		Direction facing = Direction.get(AxisDirection.POSITIVE, axis);

		SuperByteBuffer wheel = CachedBuffers.partialFacingVertical(CreateCogs.getWheel(large), state, facing)
				.shiftUV(large ? LARGE : SMALL)
				.disableDiffuse();
		KineticBlockEntityRenderer.renderRotatingBuffer(be, wheel, ms,
				buffer.getBuffer(RenderType.entitySolid(CogTextures.prepare(material, large))), light);

		float angle = large ? BracketedKineticBlockEntityRenderer.getAngleForLargeCogShaft(be, axis)
				: KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), axis);
		if (be instanceof BracketedKineticBlockEntity) {
			renderShaft(CachedBuffers.partialFacingVertical(AllPartialModels.COGWHEEL_SHAFT, state, facing), be, axis, angle, ms, buffer, light);
			return true;
		}
		for (Direction side : Iterate.directionsInAxis(axis)) {
			if (((IRotate) state.getBlock()).hasShaftTowards(be.getLevel(), be.getBlockPos(), state, side)) {
				renderShaft(state.getBlock() instanceof HalfShaftCogwheelBlock ? CogShafts.getBuffer(state, side)
						: CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, side), be, axis, angle, ms, buffer, light);
			}
		}
		return true;
	}

	private static void renderShaft(SuperByteBuffer shaft, SimpleKineticBlockEntity be, Axis axis, float angle, PoseStack ms, MultiBufferSource buffer, int light) {
		KineticBlockEntityRenderer.kineticRotationTransform(shaft, be, axis, angle, light).renderInto(ms, buffer.getBuffer(RenderType.solid()));
	}

	private static class OwnTexture extends SpriteShiftEntry {
		private final boolean large;

		OwnTexture(boolean large) {
			this.large = large;
		}

		@Override
		public float getTargetU(float u) {
			TextureAtlasSprite sprite = CogTextures.getOriginal(large);
			return (u - sprite.getU0()) / (sprite.getU1() - sprite.getU0());
		}

		@Override
		public float getTargetV(float v) {
			TextureAtlasSprite sprite = CogTextures.getOriginal(large);
			return (v - sprite.getV0()) / (sprite.getV1() - sprite.getV0());
		}
	}
}

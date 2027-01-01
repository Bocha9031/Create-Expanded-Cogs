package com.bocha.expandedcogs.client;

import com.bocha.expandedcogs.cog.CogMaterials;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CogItemModel extends BakedModelWrapper<BakedModel> {
	private final boolean large;
	private final boolean fromCreate;
	private final Map<Item, BakedModel> withMaterial = new ConcurrentHashMap<>();
	private final ItemOverrides overrides = new ItemOverrides() {
		@Override
		public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
			Item material = CogMaterials.get(stack);
			return material == null ? originalModel.getOverrides().resolve(originalModel, stack, level, entity, seed)
					: withMaterial.computeIfAbsent(material, m -> new WithMaterial(getBase(), m, large));
		}
	};

	public CogItemModel(BakedModel original, boolean large, boolean fromCreate) {
		super(original);
		this.large = large;
		this.fromCreate = fromCreate;
	}

	private BakedModel getBase() {
		return fromCreate ? CreateCogs.getWithShaft(large).get() : originalModel;
	}

	@Override
	public ItemOverrides getOverrides() {
		return overrides;
	}

	// two passes, the wheel's texture isn't in the block atlas
	private static class WithMaterial extends BakedModelWrapper<BakedModel> {
		private final Item material;
		private final boolean large;

		WithMaterial(BakedModel original, Item material, boolean large) {
			super(original);
			this.material = material;
			this.large = large;
		}

		@Override
		public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
			super.applyTransform(context, poseStack, leftHand);
			return this;
		}

		@Override
		public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
			List<BakedModel> passes = new ArrayList<>();
			for (BakedModel pass : super.getRenderPasses(stack, fabulous)) {
				passes.add(new Part(pass, material, large, false));
				passes.add(new Part(pass, material, large, true));
			}
			return passes;
		}
	}

	private static class Part extends BakedModelWrapper<BakedModel> {
		private final Item material;
		private final boolean large;
		private final boolean wheel;

		Part(BakedModel original, Item material, boolean large, boolean wheel) {
			super(original);
			this.material = material;
			this.large = large;
			this.wheel = wheel;
		}

		@Override
		public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
			return wheel ? List.of(RenderType.entityCutoutNoCull(CogTextures.prepare(material, large))) : super.getRenderTypes(stack, fabulous);
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
			return getQuads(state, side, random, ModelData.EMPTY, null);
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType renderType) {
			TextureAtlasSprite sprite = CogTextures.getOriginal(large);
			List<BakedQuad> quads = new ArrayList<>();
			for (BakedQuad quad : super.getQuads(state, side, random, data, renderType)) {
				if (quad.getSprite().contents().name().equals(sprite.contents().name()) == wheel) {
					quads.add(wheel ? withOwnTexture(quad, sprite) : quad);
				}
			}
			return quads;
		}

		private static BakedQuad withOwnTexture(BakedQuad quad, TextureAtlasSprite sprite) {
			int[] vertices = quad.getVertices().clone();
			int size = vertices.length / 4;
			for (int vertex = 0; vertex < 4; vertex++) {
				// after position and colour
				int u = vertex * size + 4;
				int v = u + 1;
				vertices[u] = Float.floatToRawIntBits((Float.intBitsToFloat(vertices[u]) - sprite.getU0()) / (sprite.getU1() - sprite.getU0()));
				vertices[v] = Float.floatToRawIntBits((Float.intBitsToFloat(vertices[v]) - sprite.getV0()) / (sprite.getV1() - sprite.getV0()));
			}
			return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), sprite, quad.isShade(), quad.hasAmbientOcclusion());
		}
	}
}

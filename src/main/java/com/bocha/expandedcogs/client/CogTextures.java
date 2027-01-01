package com.bocha.expandedcogs.client;

import com.bocha.expandedcogs.ExpandedCogsMod;
import com.bocha.expandedcogs.cog.CogMaterials;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.simibubi.create.Create;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.MipmapGenerator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CogTextures {
	private static final Map<Key, ResourceLocation> MADE = new ConcurrentHashMap<>();

	private record Key(Item material, boolean large) {
	}

	private CogTextures() {
	}

	public static TextureAtlasSprite getOriginal(boolean large) {
		return getSprite(Create.asResource(large ? "block/large_cogwheel" : "block/cogwheel"));
	}

	// any thread (Flywheel), the texture itself is made on the render thread
	public static ResourceLocation prepare(Item material, boolean large) {
		Key key = new Key(material, large);
		return MADE.computeIfAbsent(key, k -> {
			ResourceLocation item = BuiltInRegistries.ITEM.getKey(material);
			ResourceLocation id = ExpandedCogsMod.id("cog/" + (large ? "large/" : "small/") + item.getNamespace() + "/" + item.getPath());
			if (RenderSystem.isOnRenderThread()) {
				make(k, id);
			} else {
				RenderSystem.recordRenderCall(() -> make(k, id));
			}
			return id;
		});
	}

	public static void remakeAll() {
		if (RenderSystem.isOnRenderThread()) {
			MADE.forEach(CogTextures::make);
		} else {
			RenderSystem.recordRenderCall(() -> MADE.forEach(CogTextures::make));
		}
	}

	private static void make(Key key, ResourceLocation id) {
		CogPalette to = CogPalette.of(getSprite(key.material));
		NativeImage image = key.material.getDefaultInstance().is(ItemTags.PLANKS) ? makeWood(key.large, to) : makeMetal(key.large, to);
		Minecraft.getInstance().getTextureManager().register(id, new CogTexture(image));
	}

	private static NativeImage makeWood(boolean large, CogPalette planks) {
		CogPalette to = planks.spreadIfCrowded();
		TextureAtlasSprite original = getOriginal(large);
		CogPalette from = CogPalette.of(getSprite(Blocks.SPRUCE_PLANKS));
		CogPalette own = CogPalette.of(original);
		// colours won't match if a resource pack only changed one
		return recolor(original, to, color -> to.getColor((from.covers(own) ? from : own).getShade(color)));
	}

	private static NativeImage makeMetal(boolean large, CogPalette to) {
		TextureAtlasSprite grey = getSprite(ExpandedCogsMod.id(large ? "block/large_metal_cogwheel" : "block/metal_cogwheel"));
		return recolor(grey, to, color -> to.getContrastingColor((color & 0xFF) / 255f));
	}

	private static NativeImage recolor(TextureAtlasSprite sprite, CogPalette to, Int2IntFunction newColor) {
		NativeImage original = sprite.contents().getOriginalImage();
		NativeImage image = new NativeImage(original.getWidth(), original.getHeight(), false);
		int filler = 0xFF000000 | to.getColor(0.5f);
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int color = original.getPixelRGBA(x, y);
				// fill unused parts so mipmaps don't darken the edges
				image.setPixelRGBA(x, y, color >>> 24 == 0 ? filler : color & 0xFF000000 | newColor.get(color));
			}
		}
		return image;
	}

	public static TextureAtlasSprite getSprite(Item material) {
		Block block = CogMaterials.getSourceBlock(material);
		return block != null ? getSprite(block)
				: Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(material).getParticleIcon();
	}

	private static TextureAtlasSprite getSprite(ResourceLocation texture) {
		return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
	}

	private static TextureAtlasSprite getSprite(Block block) {
		return Minecraft.getInstance().getModelManager().getBlockModelShaper().getParticleIcon(block.defaultBlockState());
	}

	private static class CogTexture extends AbstractTexture {
		CogTexture(NativeImage image) {
			int levels = Math.min(4, Integer.numberOfTrailingZeros(image.getWidth() | image.getHeight()));
			NativeImage[] images = MipmapGenerator.generateMipLevels(new NativeImage[] { image }, levels);
			TextureUtil.prepareImage(getId(), levels, image.getWidth(), image.getHeight());
			for (int level = 0; level <= levels; level++) {
				images[level].upload(level, 0, 0, 0, 0, images[level].getWidth(), images[level].getHeight(), levels > 0, true);
			}
		}

		@Override
		public void load(ResourceManager resourceManager) {
		}
	}
}

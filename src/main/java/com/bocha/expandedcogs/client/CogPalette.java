package com.bocha.expandedcogs.client;

import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

// a shade is 0 (darkest) to 1 (lightest), colours are BGR
final class CogPalette {
	// vanilla planks have 7
	private static final int MAX_COLORS = 16;
	private static final int REDUCED_COLORS = 8;
	// skip colours on fewer pixels than this, like a rivet's shadow
	private static final float MIN_USE = 0.02f;
	private static final float TOLERANCE = 8;
	// min share of the brightness range for the middle third of shades
	private static final float CROWDED = 0.2f;
	private static final int SPREAD_COLORS = 7;
	// limit on that, so pale woods with a few dark lines stay pale
	private static final float MAX_SPREAD = 20;
	// how much darker than the middle the darkest shade should be
	private static final float CONTRAST = 60;
	private static final float MAX_CONTRAST = 0.7f;
	// full darkening up to the first, none from the second
	private static final float DARK = 0.1f;
	private static final float NOT_DARK = 0.3f;

	private final int[] colors;

	private CogPalette(int[] colors) {
		this.colors = colors;
	}

	static CogPalette of(TextureAtlasSprite sprite) {
		NativeImage image = sprite.contents().getOriginalImage();
		Int2IntMap counts = new Int2IntOpenHashMap();
		int total = 0;
		// other animation frames are below the first
		for (int y = 0; y < Math.min(sprite.contents().height(), image.getHeight()); y++) {
			for (int x = 0; x < Math.min(sprite.contents().width(), image.getWidth()); x++) {
				int color = image.getPixelRGBA(x, y);
				// count see-through pixels too, some woods are made of water
				if (color >>> 24 != 0) {
					counts.mergeInt(color & 0xFFFFFF, 1, Integer::sum);
					total++;
				}
			}
		}
		if (total == 0) {
			return new CogPalette(new int[] { 0xFFFFFF });
		}

		List<Integer> all = counts.keySet().intStream().boxed().sorted(Comparator.comparingDouble(CogPalette::brightness)).toList();
		if (all.size() > MAX_COLORS) {
			return new CogPalette(reduce(all, counts, total));
		}
		float minimum = total * MIN_USE;
		int[] used = all.stream().mapToInt(Integer::intValue).filter(color -> counts.get(color) >= minimum).toArray();
		return new CogPalette(used.length < 2 ? all.stream().mapToInt(Integer::intValue).toArray() : used);
	}

	private static int[] reduce(List<Integer> colors, Int2IntMap counts, int total) {
		double[][] sums = new double[REDUCED_COLORS][4];
		int seen = 0;
		for (int color : colors) {
			int count = counts.get(color);
			double[] sum = sums[Math.min(REDUCED_COLORS - 1, (int) ((seen + count / 2.0) * REDUCED_COLORS / total))];
			for (int channel = 0; channel < 3; channel++) {
				sum[channel] += (double) (color >> channel * 8 & 0xFF) * count;
			}
			sum[3] += count;
			seen += count;
		}
		return Arrays.stream(sums).filter(sum -> sum[3] > 0).mapToInt(sum -> (int) Math.round(sum[0] / sum[3])
				| (int) Math.round(sum[1] / sum[3]) << 8 | (int) Math.round(sum[2] / sum[3]) << 16).toArray();
	}

	boolean covers(CogPalette other) {
		return brightness(other.colors[0]) >= brightness(colors[0]) - TOLERANCE
				&& brightness(other.colors[other.colors.length - 1]) <= brightness(colors[colors.length - 1]) + TOLERANCE;
	}

	// for bamboo and other planks with barely any contrast
	CogPalette spreadIfCrowded() {
		float darkest = brightness(colors[0]);
		float range = brightness(colors[colors.length - 1]) - darkest;
		if (brightness(getColor(2 / 3f)) - brightness(getColor(1 / 3f)) >= range * CROWDED) {
			return this;
		}
		float change = Math.abs(darkest + range / 2 - brightness(getColor(0.5f)));
		float amount = Math.min(1, MAX_SPREAD / change);
		int[] spread = new int[SPREAD_COLORS];
		for (int i = 0; i < spread.length; i++) {
			float shade = i / (spread.length - 1f);
			float brightness = brightness(getColor(shade));
			spread[i] = getColor(getShade(brightness + (darkest + range * shade - brightness) * amount));
		}
		return new CogPalette(spread);
	}

	float getShade(int color) {
		return getShade(brightness(color));
	}

	private float getShade(float brightness) {
		if (colors.length == 1 || brightness <= brightness(colors[0])) {
			return 0;
		}
		for (int i = 1; i < colors.length; i++) {
			float lighter = brightness(colors[i]);
			if (brightness <= lighter) {
				float darker = brightness(colors[i - 1]);
				return (i - 1 + (brightness - darker) / (lighter - darker)) / (colors.length - 1);
			}
		}
		return 1;
	}

	int getColor(float shade) {
		float place = shade * (colors.length - 1);
		int index = Math.min((int) place, colors.length - 1);
		int darker = colors[index];
		int lighter = colors[Math.min(index + 1, colors.length - 1)];
		float blend = place - index;
		int color = 0;
		for (int shift = 0; shift < 24; shift += 8) {
			color |= Math.round((darker >> shift & 0xFF) * (1 - blend) + (lighter >> shift & 0xFF) * blend) << shift;
		}
		return color;
	}

	// brass has many light colours and few dark ones, going by brightness gives the dark ones their share
	private float darkenIfMostlyLight(float shade) {
		float darkest = brightness(colors[0]);
		float lightest = brightness(colors[colors.length - 1]);
		return Math.min(shade, getShade(darkest + (lightest - darkest) * shade));
	}

	// keeps dark parts visible on dark metals like netherite
	int getContrastingColor(float shade) {
		int color = getColor(darkenIfMostlyLight(shade));
		float middle = brightness(getColor(0.5f));
		float darkest = brightness(colors[0]);
		float wanted = middle - Math.min(CONTRAST, middle * MAX_CONTRAST);
		if (shade >= NOT_DARK || darkest <= wanted) {
			return color;
		}
		float amount = Math.min(1, (NOT_DARK - shade) / (NOT_DARK - DARK));
		float scale = 1 - amount * (1 - wanted / darkest);
		int darker = 0;
		for (int shift = 0; shift < 24; shift += 8) {
			darker |= Math.round((color >> shift & 0xFF) * scale) << shift;
		}
		return darker;
	}

	private static float brightness(int color) {
		return 0.299f * (color & 0xFF) + 0.587f * (color >> 8 & 0xFF) + 0.114f * (color >> 16 & 0xFF);
	}
}

package com.bocha.expandedcogs.compat;

import com.bocha.expandedcogs.ExpandedCogsMod;
import com.bocha.expandedcogs.cog.CogMaterials;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.ui.IElementHelper;

@WailaPlugin
public class ExpandedCogsJadePlugin implements IWailaPlugin {
	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockIcon(CogIcon.INSTANCE, CogWheelBlock.class);
		registration.registerBlockIcon(CogIcon.INSTANCE, EncasedCogwheelBlock.class);
	}

	private enum CogIcon implements IBlockComponentProvider {
		INSTANCE;

		private static final ResourceLocation ID = ExpandedCogsMod.id("cog_icon");

		@Override
		@Nullable
		public IElement getIcon(BlockAccessor accessor, IPluginConfig config, IElement currentIcon) {
			Item material = CogMaterials.get(accessor.getBlockEntity());
			ItemStack picked = accessor.getPickedResult();
			if (material == null || !(picked.getItem() instanceof BlockItem item && item.getBlock() instanceof CogWheelBlock)) {
				return currentIcon;
			}
			ItemStack icon = picked.copy();
			CogMaterials.set(icon, material);
			return IElementHelper.get().item(icon);
		}

		@Override
		public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		}

		@Override
		public boolean isRequired() {
			return true;
		}

		@Override
		public ResourceLocation getUid() {
			return ID;
		}
	}
}

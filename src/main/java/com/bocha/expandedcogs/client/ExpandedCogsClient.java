package com.bocha.expandedcogs.client;

import com.bocha.expandedcogs.ExpandedCogsMod;
import com.bocha.expandedcogs.init.ExpandedCogsBlockEntities;
import com.bocha.expandedcogs.init.ExpandedCogsBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogVisual;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

import java.util.List;

@Mod(value = ExpandedCogsMod.MODID, dist = Dist.CLIENT)
public class ExpandedCogsClient {
	public ExpandedCogsClient(IEventBus modEventBus) {
		CogShafts.register();
		CreateCogs.register();

		modEventBus.addListener(ExpandedCogsClient::clientSetup);
		modEventBus.addListener(ExpandedCogsClient::registerRenderers);
		modEventBus.addListener(ExpandedCogsClient::wrapModels);
		modEventBus.addListener(ExpandedCogsClient::registerReloadListeners);
		NeoForge.EVENT_BUS.addListener(ExpandedCogsClient::onTagsUpdated);
	}

	private static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			SimpleBlockEntityVisualizer.builder(ExpandedCogsBlockEntities.COGWHEEL.get())
					.factory(EncasedCogVisual::small)
					.skipVanillaRender(be -> true)
					.apply();
			SimpleBlockEntityVisualizer.builder(ExpandedCogsBlockEntities.LARGE_COGWHEEL.get())
					.factory(EncasedCogVisual::large)
					.skipVanillaRender(be -> true)
					.apply();
			for (Block block : List.of(ExpandedCogsBlocks.HALF_SHAFT_COGWHEEL.get(), ExpandedCogsBlocks.LARGE_HALF_SHAFT_COGWHEEL.get(),
					ExpandedCogsBlocks.SHAFTLESS_COGWHEEL.get(), ExpandedCogsBlocks.LARGE_SHAFTLESS_COGWHEEL.get())) {
				ItemDescription.useKey(block, "expanded_cogs.cogwheel");
				TooltipModifier.REGISTRY.register(block.asItem(), new ItemDescription.Modifier(block.asItem(), FontHelper.Palette.STANDARD_CREATE));
			}
		});
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ExpandedCogsBlockEntities.COGWHEEL.get(), EncasedCogRenderer::small);
		event.registerBlockEntityRenderer(ExpandedCogsBlockEntities.LARGE_COGWHEEL.get(), EncasedCogRenderer::large);
	}

	private static void wrapModels(ModelEvent.ModifyBakingResult event) {
		for (Block block : List.of(ExpandedCogsBlocks.HALF_SHAFT_COGWHEEL.get(), ExpandedCogsBlocks.LARGE_HALF_SHAFT_COGWHEEL.get())) {
			for (BlockState state : block.getStateDefinition().getPossibleStates()) {
				event.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(state), (id, model) -> new HalfShaftCogwheelModel(model));
			}
		}
		for (Block block : List.of(AllBlocks.COGWHEEL.get(), AllBlocks.LARGE_COGWHEEL.get(), ExpandedCogsBlocks.HALF_SHAFT_COGWHEEL.get(),
				ExpandedCogsBlocks.LARGE_HALF_SHAFT_COGWHEEL.get(), ExpandedCogsBlocks.SHAFTLESS_COGWHEEL.get(), ExpandedCogsBlocks.LARGE_SHAFTLESS_COGWHEEL.get())) {
			event.getModels().computeIfPresent(ModelResourceLocation.inventory(BuiltInRegistries.ITEM.getKey(block.asItem())),
					(id, model) -> new CogItemModel(model, ICogWheel.isLargeCog(block), block == AllBlocks.COGWHEEL.get() || block == AllBlocks.LARGE_COGWHEEL.get()));
		}
	}

	private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
		event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> CogTextures.remakeAll());
	}

	private static void onTagsUpdated(TagsUpdatedEvent event) {
		if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED) {
			CogTextures.remakeAll();
		}
	}
}

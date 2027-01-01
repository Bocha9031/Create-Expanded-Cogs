package com.bocha.expandedcogs.mixin;

import com.bocha.expandedcogs.client.CogRendering;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BracketedKineticBlockEntityRenderer.class)
public class BracketedKineticBlockEntityRendererMixin {
	@Inject(method = "renderSafe(Lcom/simibubi/create/content/kinetics/simpleRelays/BracketedKineticBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
			at = @At("HEAD"), cancellable = true)
	private void expanded_cogs$useMaterial(BracketedKineticBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay, CallbackInfo ci) {
		if (CogRendering.render(be, ms, buffer, light)) {
			ci.cancel();
		}
	}
}

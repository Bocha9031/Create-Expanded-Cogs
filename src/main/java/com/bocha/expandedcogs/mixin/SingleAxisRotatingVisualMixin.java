package com.bocha.expandedcogs.mixin;

import com.bocha.expandedcogs.client.CogModels;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.api.instance.InstanceType;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.instance.InstancerProvider;
import dev.engine_room.flywheel.api.model.Model;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SingleAxisRotatingVisual.class, priority = 1500)
public class SingleAxisRotatingVisualMixin {
	// wraps Bits 'n' Bobs, which always puts its own wood in
	@WrapOperation(method = "<init>(Ldev/engine_room/flywheel/api/visualization/VisualizationContext;Lcom/simibubi/create/content/kinetics/base/KineticBlockEntity;FLnet/minecraft/core/Direction;Ldev/engine_room/flywheel/api/model/Model;)V",
			at = @At(value = "INVOKE", target = "Ldev/engine_room/flywheel/api/instance/InstancerProvider;instancer(Ldev/engine_room/flywheel/api/instance/InstanceType;Ldev/engine_room/flywheel/api/model/Model;)Ldev/engine_room/flywheel/api/instance/Instancer;"))
	private Instancer<RotatingInstance> expanded_cogs$useMaterial(InstancerProvider provider, InstanceType<RotatingInstance> type, Model model,
			Operation<Instancer<RotatingInstance>> original, @Local(argsOnly = true) KineticBlockEntity blockEntity) {
		Model made = CogModels.withMaterial(blockEntity);
		return made == null ? original.call(provider, type, model) : provider.instancer(type, made);
	}
}

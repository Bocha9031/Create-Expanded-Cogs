package com.bocha.expandedcogs.mixin;

import com.bocha.expandedcogs.block.HalfShaftCogwheelBlock;
import com.bocha.expandedcogs.client.CogModels;
import com.bocha.expandedcogs.client.CogShafts;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogVisual;
import dev.engine_room.flywheel.api.instance.InstanceType;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.instance.InstancerProvider;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EncasedCogVisual.class, priority = 1500)
public abstract class EncasedCogVisualMixin extends KineticBlockEntityVisual<KineticBlockEntity> {
	@Shadow
	@Final
	private boolean large;
	@Shadow
	@Final
	@Nullable
	protected RotatingInstance rotatingTopShaft;
	@Shadow
	@Final
	@Nullable
	protected RotatingInstance rotatingBottomShaft;

	private EncasedCogVisualMixin(VisualizationContext context, KineticBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
	}

	// wraps Bits 'n' Bobs, which always puts its own wood in
	@WrapOperation(method = "<init>",
			at = @At(value = "INVOKE", ordinal = 0, target = "Ldev/engine_room/flywheel/api/instance/InstancerProvider;instancer(Ldev/engine_room/flywheel/api/instance/InstanceType;Ldev/engine_room/flywheel/api/model/Model;)Ldev/engine_room/flywheel/api/instance/Instancer;"))
	private Instancer<RotatingInstance> expanded_cogs$useMaterial(InstancerProvider provider, InstanceType<RotatingInstance> type, Model model,
			Operation<Instancer<RotatingInstance>> original, @Local(argsOnly = true) KineticBlockEntity blockEntity) {
		Model made = CogModels.withMaterial(blockEntity);
		return made == null ? original.call(provider, type, model) : provider.instancer(type, made);
	}

	@WrapOperation(method = "<init>",
			at = @At(value = "INVOKE", target = "Ldev/engine_room/flywheel/lib/model/Models;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;)Ldev/engine_room/flywheel/api/model/Model;"))
	private Model expanded_cogs$useCogwheelShaft(PartialModel model, Operation<Model> original, @Local Direction side) {
		return original.call(blockState.getBlock() instanceof HalfShaftCogwheelBlock ? CogShafts.get(side) : model);
	}

	@WrapOperation(method = "<init>",
			at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/kinetics/base/RotatingInstance;rotateToFace(Lnet/minecraft/core/Direction;Lnet/minecraft/core/Direction;)Lcom/simibubi/create/content/kinetics/base/RotatingInstance;"))
	private RotatingInstance expanded_cogs$turnCogwheelShaft(RotatingInstance shaft, Direction from, Direction side, Operation<RotatingInstance> original) {
		return blockState.getBlock() instanceof HalfShaftCogwheelBlock ? shaft.rotateToFace(side.getAxis()) : original.call(shaft, from, side);
	}

	// speed changes reset the shaft to a large wheel's angle
	@Inject(method = "update", at = @At("RETURN"))
	private void expanded_cogs$keepShaftAligned(float partialTick, CallbackInfo ci) {
		if (!large || !(blockState.getBlock() instanceof HalfShaftCogwheelBlock)) {
			return;
		}
		float angle = BracketedKineticBlockEntityRenderer.getShaftAngleOffset(rotationAxis(), pos);
		if (rotatingTopShaft != null) {
			rotatingTopShaft.setRotationOffset(angle).setChanged();
		}
		if (rotatingBottomShaft != null) {
			rotatingBottomShaft.setRotationOffset(angle).setChanged();
		}
	}
}

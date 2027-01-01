package com.bocha.expandedcogs.block;

import com.bocha.expandedcogs.init.ExpandedCogsBlockEntities;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class CogwheelBlockEntity extends SimpleKineticBlockEntity implements TransformableBlockEntity {
	public CogwheelBlockEntity(BlockPos pos, BlockState state) {
		super((ICogWheel.isLargeCog(state) ? ExpandedCogsBlockEntities.LARGE_COGWHEEL : ExpandedCogsBlockEntities.COGWHEEL).get(), pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(new BracketedBlockEntityBehaviour(this, state -> state.getBlock() instanceof HalfShaftCogwheelBlock));
		super.addBehaviours(behaviours);
	}

	@Override
	public void transform(BlockEntity blockEntity, StructureTransform transform) {
		getBehaviour(BracketedBlockEntityBehaviour.TYPE).transformBracket(transform);
	}
}

package com.bocha.expandedcogs.cog;

import com.bocha.expandedcogs.block.HalfShaftCogwheelBlock;
import com.bocha.expandedcogs.init.ExpandedCogsBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import org.jetbrains.annotations.Nullable;

public final class ShaftRemoval {
	// half the wheel's 4 pixels, plus a bit
	private static final double WHEEL = 2.01 / 16;

	private ShaftRemoval() {
	}

	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		if (!player.isShiftKeyDown() || player.isSpectator() || !player.mayBuild()
				|| !(event.getItemStack().getItem() instanceof WrenchItem)) {
			return;
		}
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		boolean normal = AllBlocks.COGWHEEL.has(state) || AllBlocks.LARGE_COGWHEEL.has(state);
		if (!normal && !(state.getBlock() instanceof HalfShaftCogwheelBlock)) {
			return;
		}
		Direction end = getClickedEnd(state, pos, event.getHitVec().getLocation());
		if (end == null) {
			return;
		}

		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
		if (level.isClientSide) {
			return;
		}
		// no break event, Bits 'n' Bobs would drop the chain
		if (!Protection.canBuild(level, pos, player)) {
			return;
		}
		boolean large = ICogWheel.isLargeCog(state);
		BlockState without = normal
				? HalfShaftCogwheelBlock.withShaftSide((large ? ExpandedCogsBlocks.LARGE_HALF_SHAFT_COGWHEEL : ExpandedCogsBlocks.HALF_SHAFT_COGWHEEL)
						.get().defaultBlockState(), end.getOpposite())
				: (large ? ExpandedCogsBlocks.LARGE_SHAFTLESS_COGWHEEL : ExpandedCogsBlocks.SHAFTLESS_COGWHEEL)
						.get().defaultBlockState().setValue(CogWheelBlock.AXIS, end.getAxis());
		KineticBlockEntity.switchToBlockState(level, pos, without.setValue(CogWheelBlock.WATERLOGGED, state.getValue(CogWheelBlock.WATERLOGGED)));
		if (!normal && !player.hasInfiniteMaterials()) {
			player.getInventory().placeItemBackInInventory(AllBlocks.SHAFT.asStack());
		}
		IWrenchable.playRemoveSound(level, pos);
	}

	@Nullable
	private static Direction getClickedEnd(BlockState state, BlockPos pos, Vec3 hit) {
		Axis axis = state.getValue(CogWheelBlock.AXIS);
		double fromMiddle = hit.get(axis) - pos.get(axis) - 0.5;
		if (Math.abs(fromMiddle) <= WHEEL) {
			return null;
		}
		return Direction.get(fromMiddle > 0 ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE, axis);
	}
}

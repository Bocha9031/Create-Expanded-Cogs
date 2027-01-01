package com.bocha.expandedcogs.block;

import com.bocha.expandedcogs.init.ExpandedCogsBlockEntities;
import com.bocha.expandedcogs.cog.Protection;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class ShaftlessCogwheelBlock extends CogWheelBlock {
	private static final Map<Axis, VoxelShape> SMALL_SHAPES = shapes(2);
	private static final Map<Axis, VoxelShape> LARGE_SHAPES = shapes(0);

	public ShaftlessCogwheelBlock(boolean large, Properties properties) {
		super(large, properties);
	}

	@Override
	public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
		return false;
	}

	// material carries over in KineticBlockEntityMixin
	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hitResult) {
		if (player.isShiftKeyDown() || !player.mayBuild() || !AllBlocks.SHAFT.isIn(stack)) {
			return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
		}
		if (!level.isClientSide && Protection.canBuild(level, pos, player)) {
			addShaft(state, level, pos, player);
			stack.consume(1, player);
		}
		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}

	static void addShaft(BlockState state, Level level, BlockPos pos, Player player) {
		BlockState withShaft = (ICogWheel.isLargeCog(state) ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL).getDefaultState()
				.setValue(AXIS, state.getValue(AXIS))
				.setValue(WATERLOGGED, state.getValue(WATERLOGGED));
		KineticBlockEntity.switchToBlockState(level, pos, withShaft);
		SoundType sound = withShaft.getSoundType(level, pos, player);
		level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return (isLargeCog() ? LARGE_SHAPES : SMALL_SHAPES).get(state.getValue(AXIS));
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
		return isLargeCog() ? ExpandedCogsBlockEntities.LARGE_COGWHEEL.get() : ExpandedCogsBlockEntities.COGWHEEL.get();
	}

	private static Map<Axis, VoxelShape> shapes(int inset) {
		Map<Axis, VoxelShape> shapes = new EnumMap<>(Axis.class);
		for (Axis axis : Axis.values()) {
			shapes.put(axis, disc(axis, inset));
		}
		return shapes;
	}

	static VoxelShape disc(Axis axis, int inset) {
		int far = 16 - inset;
		return switch (axis) {
			case X -> Block.box(6, inset, inset, 10, far, far);
			case Y -> Block.box(inset, 6, inset, far, 10, far);
			case Z -> Block.box(inset, inset, 6, far, far, 10);
		};
	}
}

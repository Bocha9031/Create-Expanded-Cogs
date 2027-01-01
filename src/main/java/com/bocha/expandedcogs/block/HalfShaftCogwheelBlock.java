package com.bocha.expandedcogs.block;

import com.bocha.expandedcogs.init.ExpandedCogsBlockEntities;
import com.bocha.expandedcogs.cog.Protection;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.contraption.transformable.TransformableBlock;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class HalfShaftCogwheelBlock extends CogWheelBlock implements TransformableBlock {
	// positive = up, south or east
	public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");

	private static final Map<Direction, VoxelShape> SMALL_SHAPES = shapes(2);
	private static final Map<Direction, VoxelShape> LARGE_SHAPES = shapes(0);

	public HalfShaftCogwheelBlock(boolean large, Properties properties) {
		super(large, properties);
		registerDefaultState(defaultBlockState().setValue(POSITIVE, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder.add(POSITIVE));
	}

	public static Direction getShaftSide(BlockState state) {
		return Direction.get(state.getValue(POSITIVE) ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE, state.getValue(AXIS));
	}

	public static BlockState withShaftSide(BlockState state, Direction side) {
		return state.setValue(AXIS, side.getAxis()).setValue(POSITIVE, side.getAxisDirection() == AxisDirection.POSITIVE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		Player player = context.getPlayer();
		if (state == null || player == null) {
			return state;
		}
		Direction clicked = context.getClickedFace();
		return withShaftSide(state, player.isShiftKeyDown() ? clicked : clicked.getOpposite());
	}

	// shaft isn't used up, since wrenching one end off doesn't give one back
	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hitResult) {
		Vec3 fromMiddle = hitResult.getLocation().subtract(Vec3.atCenterOf(pos));
		boolean emptySide = fromMiddle.dot(Vec3.atLowerCornerOf(getShaftSide(state).getNormal())) < 0;
		if (player.isShiftKeyDown() || !player.mayBuild() || !AllBlocks.SHAFT.isIn(stack) || !emptySide) {
			return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
		}
		if (!level.isClientSide && Protection.canBuild(level, pos, player)) {
			ShaftlessCogwheelBlock.addShaft(state, level, pos, player);
		}
		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
		return face == getShaftSide(state);
	}

	@Override
	protected boolean areStatesKineticallyEquivalent(BlockState oldState, BlockState newState) {
		return super.areStatesKineticallyEquivalent(oldState, newState) && getShaftSide(oldState) == getShaftSide(newState);
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return withShaftSide(state, rotation.rotate(getShaftSide(state)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return withShaftSide(state, mirror.mirror(getShaftSide(state)));
	}

	// contraptions can rotate around any axis
	@Override
	public BlockState transform(BlockState state, StructureTransform transform) {
		Direction side = transform.mirrorFacing(getShaftSide(state));
		return withShaftSide(state, transform.rotationAxis == null ? side : transform.rotateFacing(side));
	}

	@Override
	public BlockState getRotatedBlockState(BlockState state, Direction targetedFace) {
		return withShaftSide(state, getShaftSide(state).getClockWise(targetedFace.getAxis()));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return (isLargeCog() ? LARGE_SHAPES : SMALL_SHAPES).get(getShaftSide(state));
	}

	@Override
	public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
		return isLargeCog() ? ExpandedCogsBlockEntities.LARGE_COGWHEEL.get() : ExpandedCogsBlockEntities.COGWHEEL.get();
	}

	private static Map<Direction, VoxelShape> shapes(int inset) {
		Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
		for (Direction side : Direction.values()) {
			VoxelShape disc = ShaftlessCogwheelBlock.disc(side.getAxis(), inset);
			boolean positive = side.getAxisDirection() == AxisDirection.POSITIVE;
			int from = positive ? 8 : 0;
			int to = positive ? 16 : 8;
			VoxelShape stub = switch (side.getAxis()) {
				case X -> Block.box(from, 5, 5, to, 11, 11);
				case Y -> Block.box(5, from, 5, 11, to, 11);
				case Z -> Block.box(5, 5, from, 11, 11, to);
			};
			shapes.put(side, Shapes.or(disc, stub));
		}
		return shapes;
	}
}

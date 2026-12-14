package dev.egg.villagernautics.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class AbstractVillagerBlock extends DirectionalBlock {

    public static final MapCodec<AbstractVillagerBlock> CODEC = simpleCodec(AbstractVillagerBlock::new);
    public static final DirectionProperty ROTATION = DirectionProperty.create("rotation", Direction.Plane.HORIZONTAL);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    protected static final VoxelShape[][] shapes_upper = new VoxelShape[6][2];
    protected static final VoxelShape[][] shapes_lower = new VoxelShape[6][2];

    static {
        VoxelShape lower = Shapes.or(Block.box(4.0, 0.0, 6.0, 12.0, 12.0, 10.0), Block.box(4.0, 12.0, 5.0, 12.0, 16.0, 11.0));
        VoxelShape upper = Shapes.or(Block.box(4.0, 0.0, 5.0, 12.0, 8.0, 11.0), Block.box(4.0, 8.0, 4.0, 12.0, 16.0, 12.0));

        for (Direction facing : Direction.values()) {
            for (int i = 0; i < 2; i++) {
                shapes_lower[facing.ordinal()][i] = orient(lower, facing, i == 1);
                shapes_upper[facing.ordinal()][i] = orient(upper, facing, i == 1);
            }
        }
    }

    private static VoxelShape orient(VoxelShape shape, Direction facing, boolean sideways) {
        VoxelShape[] result = { Shapes.empty() };

        shape.forAllBoxes((x1, y1, z1, x2, y2, z2) -> {
            double ax = sideways ? z1 : x1;
            double bx = sideways ? z2 : x2;
            double az = sideways ? x1 : z1;
            double bz = sideways ? x2 : z2;

            VoxelShape box = switch (facing) {
                case UP    -> Shapes.box(ax, y1, az, bx, y2, bz);
                case DOWN  -> Shapes.box(ax, 1 - y2, az, bx, 1 - y1, bz);
                case NORTH -> Shapes.box(ax, az, 1 - y2, bx, bz, 1 - y1);
                case SOUTH -> Shapes.box(ax, az, y1, bx, bz, y2);
                case WEST  -> Shapes.box(1 - y2, az, ax, 1 - y1, bz, bx);
                case EAST  -> Shapes.box(y1, az, ax, y2, bz, bx);
            };

            result[0] = Shapes.or(result[0], box);
        });

        return result[0];
    }

    public AbstractVillagerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
                this.stateDefinition
                        .any()
                        .setValue(FACING, Direction.UP)
                        .setValue(ROTATION, Direction.NORTH)
                        .setValue(HALF, DoubleBlockHalf.LOWER)
        );
    }

    @Override
    protected @NotNull MapCodec<AbstractVillagerBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getClickedFace();
        Direction rotation;

        BlockPos pos = context.getClickedPos();
        BlockPos other = pos.offset(facing.getNormal());
        if (other.getY() >= context.getLevel().getMaxBuildHeight() ||
                !context.getLevel().getBlockState(pos).canBeReplaced(context) ||
                !context.getLevel().getBlockState(other).canBeReplaced(context)) {
            return null;
        }

        if (facing.getAxis().isVertical()) {
            Direction horizontal = context.getHorizontalDirection();

            boolean opposite = facing != Direction.DOWN || horizontal.getAxis() != Direction.Axis.Z;
            rotation = opposite ? horizontal.getOpposite() : horizontal;
        } else {
            Direction closest = context.getNearestLookingDirection();

            if (closest.getAxis().isVertical() || closest == facing.getOpposite()) {
                rotation = context.getNearestLookingVerticalDirection() == Direction.UP ? Direction.NORTH : Direction.SOUTH;
            } else {
                rotation = Direction.from2DDataValue(Math.floorMod(closest.get2DDataValue() - facing.get2DDataValue(), 4));
            }
        }

        return this.defaultBlockState().setValue(FACING, facing).setValue(ROTATION, rotation).setValue(HALF, DoubleBlockHalf.LOWER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, @NotNull ItemStack stack) {
        level.setBlock(pos.offset(state.getValue(FACING).getNormal()), state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Player player) {
        if (!level.isClientSide) {
            BlockPos otherPos = getOtherPos(pos, state);
            BlockState blockstate = level.getBlockState(otherPos);
            if (blockstate.is(state.getBlock())) {
                level.destroyBlock(otherPos, false);
            }
        }

        return super.playerWillDestroy(level, pos, state, player);
    }

    private BlockPos getOtherPos(BlockPos pos, BlockState state) {
        DoubleBlockHalf doubleblockhalf = state.getValue(HALF);
        if (doubleblockhalf == DoubleBlockHalf.UPPER) {
            return pos.offset(state.getValue(FACING).getOpposite().getNormal());
        }
        return pos.offset(state.getValue(FACING).getNormal());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        builder.add(FACING, ROTATION, HALF);
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        int facing = state.getValue(FACING).ordinal();
        int turn = state.getValue(ROTATION).getAxis() == Direction.Axis.X ? 1 : 0;

        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? shapes_lower[facing][turn] : shapes_upper[facing][turn];
    }
}

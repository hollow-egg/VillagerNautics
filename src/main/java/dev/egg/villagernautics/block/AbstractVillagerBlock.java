package dev.egg.villagernautics.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

public class AbstractVillagerBlock extends DirectionalBlock {

    public static final MapCodec<AbstractVillagerBlock> CODEC = simpleCodec(AbstractVillagerBlock::new);
    public static final DirectionProperty ROTATION = DirectionProperty.create("rotation", Direction.Plane.HORIZONTAL);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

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
}

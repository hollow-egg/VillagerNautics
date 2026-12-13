package dev.egg.villagernautics.block;

import dev.ryanhcode.sable.api.block.BlockSubLevelLiftProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class VillagerSail extends VillagerBlock implements BlockSubLevelLiftProvider {

    public VillagerSail(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull Direction sable$getNormal(BlockState state) {
        Direction facing = state.getValue(FACING);
        Direction rotation = state.getValue(ROTATION);
        return switch (facing) {
            case NORTH -> facing;
            case SOUTH -> facing;
            case WEST -> facing;
            case EAST -> facing;
            case UP -> rotation.getOpposite();
            case DOWN -> rotation;
        };
    }
}

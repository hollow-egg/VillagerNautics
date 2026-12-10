package dev.egg.villagernautics.compat;

import dev.egg.villagernautics.block.VillagerBlock;
import dev.simulated_team.simulated.index.SimBlockMovementChecks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.List;

public class SimulatedCompat {
    public static void register() {
        SimBlockMovementChecks.registerAdditionalBlocks((state, level, pos, visited) -> {
            if (!(state.getBlock() instanceof VillagerBlock)) return List.of();
            Direction facing = state.getValue(VillagerBlock.FACING);
            BlockPos other = state.getValue(VillagerBlock.HALF) == DoubleBlockHalf.LOWER
                    ? pos.relative(facing)
                    : pos.relative(facing.getOpposite());

            if (visited.contains(other)) return List.of();
            return List.of(other);
        });
    }
}
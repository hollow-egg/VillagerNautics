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
        return state.getValue(FACING).getOpposite();
    }
}

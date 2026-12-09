package dev.egg.villagernautics.block;

import dev.egg.villagernautics.VillagerNautics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class VillagerBlockEntity extends BlockEntity {
    public VillagerBlockEntity(BlockPos pos, BlockState blockState) {
        super(VillagerNautics.VILLAGER_BLOCK_ENTITY.get(), pos, blockState);
    }
}

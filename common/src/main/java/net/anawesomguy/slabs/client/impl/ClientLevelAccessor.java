package net.anawesomguy.slabs.client.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface ClientLevelAccessor {
    // EXTENSIONS //

    void slabs$markMiningSlabHalf(int id, boolean topHalf);

    // ACCESSORS //

    void slabs$addBreakingParticles(BlockPos pos, Direction direction, BlockState blockState);

    void slabs$playBreakingSound(BlockPos pos, BlockState blockState);
}

package net.anawesomguy.slabs.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;

public class TargetedBlockDestructionProgress extends BlockDestructionProgress {
    public final boolean topHalf;

    public TargetedBlockDestructionProgress(int id, BlockPos pos, boolean topHalf) {
        super(id, pos);
        this.topHalf = topHalf;
    }
}

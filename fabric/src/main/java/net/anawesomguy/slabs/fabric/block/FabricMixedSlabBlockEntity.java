package net.anawesomguy.slabs.fabric.block;

import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class FabricMixedSlabBlockEntity extends CommonMixedSlabBlockEntity {
    public FabricMixedSlabBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(worldPosition, blockState);
    }

    @Override
    public BlockStatePair getRenderData() {
        return new BlockStatePair(this.topState, this.bottomState);
    }
}

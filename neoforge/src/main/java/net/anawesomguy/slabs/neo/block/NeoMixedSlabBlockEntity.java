package net.anawesomguy.slabs.neo.block;

import net.anawesomguy.slabs.block.MixedSlabBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;

public class NeoMixedSlabBlockEntity extends MixedSlabBlockEntity {
    public static final ModelProperty<BlockStatePair> MODEL_DATA_KEY =
        new ModelProperty<>(
            pair -> !pair.top().isAir() &&
                MixedSlabBlockEntity.isSimpleSlabBlock(pair.top().getBlock()) &&
                !pair.bottom().isAir() &&
                MixedSlabBlockEntity.isSimpleSlabBlock(pair.bottom().getBlock()));

    public NeoMixedSlabBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(worldPosition, blockState);
    }

    @Override
    public ModelData getModelData() {
        return ModelData.of(MODEL_DATA_KEY, new BlockStatePair(this.topState, this.bottomState));
    }
}

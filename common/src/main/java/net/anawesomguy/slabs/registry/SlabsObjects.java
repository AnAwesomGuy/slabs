package net.anawesomguy.slabs.registry;

import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Set;

public interface SlabsObjects {
    Block MIXED_SLAB_BLOCK =
        LoaderUtil.instance()
                  .createMixedSlabBlock( // doesn't have any properties because we're gonna be stealing them
                      BlockBehaviour.Properties.of()
                                               .noLootTable()
                                               .setId(ResourceKey.create(Registries.BLOCK, Slabs.MIXED_SLAB_ID)));

    BlockEntityType<CommonMixedSlabBlockEntity> MIXED_SLAB_BLOCK_TYPE =
        new BlockEntityType<>(LoaderUtil.instance()::createMixedSlabBlockEntity, Set.of(MIXED_SLAB_BLOCK));
}

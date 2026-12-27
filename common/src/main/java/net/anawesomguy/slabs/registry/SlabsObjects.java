package net.anawesomguy.slabs.registry;

import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.block.MixedSlabBlock;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Set;

public interface SlabsObjects {
    MixedSlabBlock MIXED_SLAB_BLOCK =
        LoaderUtil.instance()
                  .createMixedSlabBlock( // doesn't have any properties because we're gonna be stealing them
                      BlockBehaviour.Properties.of()
                                               .noLootTable()
                                               .setId(ResourceKey.create(Registries.BLOCK, Slabs.MIXED_SLAB_ID)));

    BlockEntityType<CommonMixedSlabBlockEntity> MIXED_SLAB_BLOCK_TYPE =
        new BlockEntityType<>(LoaderUtil.instance()::createMixedSlabBlockEntity, Set.of(MIXED_SLAB_BLOCK));

    // not in any creative mode tab or anything, get it only by shift middle-clicking a mixed slab block
    BlockItem MIXED_SLAB_BLOCK_ITEM = new BlockItem(
        MIXED_SLAB_BLOCK,
        new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Slabs.MIXED_SLAB_ID))
    );

    //TODO tooltips! (ItemTooltipCallback on Fabric and ItemTooltipEvent on Neo)
    DataComponentType<CommonMixedSlabBlockEntity.BlockStatePair> MIXED_SLAB_DATA =
        DataComponentType.<CommonMixedSlabBlockEntity.BlockStatePair>builder()
                         .persistent(CommonMixedSlabBlockEntity.BlockStatePair.CODEC)
                         .networkSynchronized(CommonMixedSlabBlockEntity.BlockStatePair.STREAM_CODEC)
            .cacheEncoding()
                         .build();
}

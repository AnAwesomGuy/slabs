package net.anawesomguy.slabs.registry;

import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.block.MixedSlabBlock;
import net.anawesomguy.slabs.block.MixedSlabBlockEntity;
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
                                               .noLootTable() // implemented in #getDrops
                                               .noSound() // implemented through mixins (BlockItemMixin, fabric.Entity,Player,LivingEntityMixin) and Neo's extensions (NeoMixedSlabBlock)
                                               .setId(ResourceKey.create(Registries.BLOCK, Slabs.MIXED_SLAB_ID)));

    BlockEntityType<MixedSlabBlockEntity> MIXED_SLAB_BLOCK_TYPE =
        new BlockEntityType<>(MIXED_SLAB_BLOCK::newBlockEntity, Set.of(MIXED_SLAB_BLOCK));

    // not in any creative mode tab or anything, get it only by shift middle-clicking a mixed slab block
    BlockItem MIXED_SLAB_BLOCK_ITEM = new BlockItem(
        MIXED_SLAB_BLOCK,
        new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Slabs.MIXED_SLAB_ID))
                             .useBlockDescriptionPrefix()
    );

    // tooltips with ItemComponentTooltipProviderRegistry on Fabric and RegisterTooltipAppendersEvent on Neo
    DataComponentType<MixedSlabBlockEntity.BlockStatePair> MIXED_SLAB_DATA =
        DataComponentType.<MixedSlabBlockEntity.BlockStatePair>builder()
                         .persistent(MixedSlabBlockEntity.BlockStatePair.CODEC)
                         .networkSynchronized(MixedSlabBlockEntity.BlockStatePair.STREAM_CODEC)
                         // .cacheEncoding()
                         .build();
}

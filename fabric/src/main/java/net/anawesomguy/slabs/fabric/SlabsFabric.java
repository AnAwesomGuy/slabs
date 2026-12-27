package net.anawesomguy.slabs.fabric;

import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.network.BlockBreakEffectsClientboundPayload;
import net.anawesomguy.slabs.network.TargetSlabHalfClientboundPayload;
import net.anawesomguy.slabs.network.TargetSlabHalfServerboundPayload;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public final class SlabsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        LoaderUtil.setInstance(new FabricLoaderUtil());

        // REGISTRY REGISTRATION //

        Registry.register(BuiltInRegistries.BLOCK, Slabs.MIXED_SLAB_ID, SlabsObjects.MIXED_SLAB_BLOCK);
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                          Slabs.MIXED_SLAB_ID,
                          SlabsObjects.MIXED_SLAB_BLOCK_TYPE);
        Registry.register(BuiltInRegistries.ITEM, Slabs.MIXED_SLAB_ID, SlabsObjects.MIXED_SLAB_BLOCK_ITEM);
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Slabs.MIXED_SLAB_ID, SlabsObjects.MIXED_SLAB_DATA);

        // NETWORKING REGISTRATION //

        PayloadTypeRegistry.serverboundPlay()
                           .register(TargetSlabHalfServerboundPayload.TYPE, TargetSlabHalfServerboundPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
            TargetSlabHalfServerboundPayload.TYPE,
            (payload, context) -> payload.execute(context.player()));

        // handlers in client initializer
        PayloadTypeRegistry.clientboundPlay()
                           .register(TargetSlabHalfClientboundPayload.TYPE, TargetSlabHalfClientboundPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay()
                           .register(BlockBreakEffectsClientboundPayload.TYPE,
                                     BlockBreakEffectsClientboundPayload.CODEC);

        // EVENTS //

        // implemented in Neo on NeoMixedSlabBlock#getCloneItemStack
        PlayerPickItemEvents.BLOCK.register((player, pos, state, includeData) -> {
            if (!state.is(SlabsObjects.MIXED_SLAB_BLOCK))
                return null; // pass, we don't care

            if (includeData) // components are added for me in ServerGamePacketListenerImpl#handlePickItemFromBlock
                return SlabsObjects.MIXED_SLAB_BLOCK_ITEM.getDefaultInstance();

            if (player.level().getBlockEntity(pos) instanceof CommonMixedSlabBlockEntity mixedSlab) {
                // can't use the player game mode extension thing because that is only updated on block left click
                Boolean topHalf = Slabs.lookingAtTopHalf(player);
                if (topHalf != null)
                    return (topHalf ?
                        mixedSlab.getTopState() :
                        mixedSlab.getBottomState()
                    ).getCloneItemStack(player.level(), pos, false);
            } else
                Slabs.LOGGER.warn("PlayerPickItemEvents.BLOCK: Strange block entity at [{}]", pos.toShortString());

            return ItemStack.EMPTY;
        });
    }
}

package net.anawesomguy.slabs.neo;

import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.neo.client.SlabsClientNeo;
import net.anawesomguy.slabs.network.BlockBreakEffectsClientboundPayload;
import net.anawesomguy.slabs.network.TargetSlabHalfClientboundPayload;
import net.anawesomguy.slabs.network.TargetSlabHalfServerboundPayload;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

// @EventBusSubscriber
@Mod(Slabs.MOD_ID)
public final class SlabsNeo {
    public SlabsNeo(IEventBus bus, Dist dist) {
        LoaderUtil.setInstance(new NeoLoaderUtil());

        // client initalizer
        if (dist.isClient())
            SlabsClientNeo.onClientInitialize(bus);

        // register objects
        bus.addListener((RegisterEvent event) -> {
            event.register(Registries.BLOCK, Slabs.MIXED_SLAB_ID, () -> SlabsObjects.MIXED_SLAB_BLOCK);
            event.register(Registries.BLOCK_ENTITY_TYPE, Slabs.MIXED_SLAB_ID, () -> SlabsObjects.MIXED_SLAB_BLOCK_TYPE);
            event.register(Registries.ITEM, Slabs.MIXED_SLAB_ID, () -> SlabsObjects.MIXED_SLAB_BLOCK_ITEM);
            event.register(Registries.DATA_COMPONENT_TYPE, Slabs.MIXED_SLAB_ID, () -> SlabsObjects.MIXED_SLAB_DATA);
        });

        // networking registration
        bus.addListener((RegisterPayloadHandlersEvent event) -> {
            event.registrar(TargetSlabHalfServerboundPayload.VERSION)
                 .playToServer(
                     TargetSlabHalfServerboundPayload.TYPE,
                     TargetSlabHalfServerboundPayload.CODEC,
                     (payload, context) -> payload.execute((ServerPlayer)context.player())
                 ).playToClient(
                     TargetSlabHalfClientboundPayload.TYPE,
                     TargetSlabHalfClientboundPayload.CODEC
                 ).playToClient(
                     BlockBreakEffectsClientboundPayload.TYPE,
                     BlockBreakEffectsClientboundPayload.CODEC
                 );
            // handlers in client initializer for clientbound payloads
        });
    }
}

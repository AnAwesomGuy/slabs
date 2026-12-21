package net.anawesomguy.slabs.neo.client;

import net.anawesomguy.slabs.SidedUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.client.SidedUtilClient;
import net.anawesomguy.slabs.client.impl.ClientLevelAccessor;
import net.anawesomguy.slabs.neo.client.block.NeoMixedSlabBlockStateModel;
import net.anawesomguy.slabs.network.BlockBreakEffectsClientboundPayload;
import net.anawesomguy.slabs.network.TargetSlabHalfClientboundPayload;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class SlabsClientNeo {
    public static void onClientInitialize(IEventBus bus) {
        SidedUtil.setInstance(new SidedUtilClient());

        // bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
        //     event.registerBlockEntityRenderer(SlabsObjects.MIXED_SLAB_BLOCK_TYPE, MixedSlabBlockRenderer::new);
        // });

        // 26.3
        // bus.addListener((RegisterBlockStateModels event) -> {
        //     event.registerModel(Slabss.MIXED_SLAB_ID, NeoMixedSlabBlockStateModel.Unbaked.CODEC);
        // });

        bus.addListener((RegisterEvent event) -> {
            event.register(NeoForgeClientRegistries.BLOCK_STATE_MODEL_TYPE.key(),
                           Slabs.MIXED_SLAB_ID,
                           () -> NeoMixedSlabBlockStateModel.Unbaked.CODEC);
        });

        bus.addListener((RegisterClientPayloadHandlersEvent event) -> {
            event.register(TargetSlabHalfClientboundPayload.TYPE, (payload, context) -> {
                ((ClientLevelAccessor)context.player().level()).slabs$markMiningSlabHalf(payload.id(),
                                                                                         payload.topHalf());
            });
            event.register(BlockBreakEffectsClientboundPayload.TYPE, (payload, context) -> {
                payload.execute((ClientLevel)context.player().level());
            });
        });
    }
}

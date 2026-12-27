package net.anawesomguy.slabs.fabric.client;

import net.anawesomguy.slabs.SidedUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.client.SidedUtilClient;
import net.anawesomguy.slabs.client.block.MixedSlabSpecialRenderer;
import net.anawesomguy.slabs.client.impl.ClientLevelAccessor;
import net.anawesomguy.slabs.fabric.client.block.FabricMixedSlabBlockStateModel;
import net.anawesomguy.slabs.network.BlockBreakEffectsClientboundPayload;
import net.anawesomguy.slabs.network.TargetSlabHalfClientboundPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;

public final class SlabsClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SidedUtil.setInstance(new SidedUtilClient());

        // BlockEntityRenderers.register(SlabsObjects.MIXED_SLAB_BLOCK_TYPE, MixedSlabBlockRenderer::new);

        CustomUnbakedBlockStateModel.register(Slabs.MIXED_SLAB_ID, FabricMixedSlabBlockStateModel.Unbaked.CODEC);
        Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
                          Slabs.MIXED_SLAB_ID,
                          MixedSlabSpecialRenderer.Unbaked.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(TargetSlabHalfClientboundPayload.TYPE, (payload, context) -> {
            ((ClientLevelAccessor)context.player().level()).slabs$markMiningSlabHalf(payload.id(), payload.topHalf());
        });

        ClientPlayNetworking.registerGlobalReceiver(BlockBreakEffectsClientboundPayload.TYPE, (payload, context) -> {
            payload.execute((ClientLevel)context.player().level());
        });
    }
}

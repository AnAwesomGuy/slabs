package net.anawesomguy.slabs.neo.client;

import net.anawesomguy.slabs.SidedUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.client.SidedUtilClient;
import net.anawesomguy.slabs.client.impl.ClientLevelAccessor;
import net.anawesomguy.slabs.client.item.MixedSlabItemModel;
import net.anawesomguy.slabs.client.item.MixedSlabSpecialRenderer;
import net.anawesomguy.slabs.neo.client.block.NeoMixedSlabBlockStateModel;
import net.anawesomguy.slabs.network.BlockBreakEffectsClientboundPayload;
import net.anawesomguy.slabs.network.TargetSlabHalfClientboundPayload;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.common.tooltip.TooltipAppender;
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

// @EventBusSubscriber(value = Dist.CLIENT, modid = Slabs.MOD_ID)
public final class SlabsClientNeo {
    public static void onClientInitialize(IEventBus bus) {
        SidedUtil.setInstance(new SidedUtilClient());

        // 26.3
        // bus.addListener((RegisterBlockStateModels event) -> {
        //     event.registerModel(Slabss.MIXED_SLAB_ID, NeoMixedSlabBlockStateModel.Unbaked.CODEC);
        // });

        // 26.4
        bus.addListener((RegisterEvent event) -> {
            event.register(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE,
                           Slabs.MIXED_SLAB_ID,
                           () -> NeoMixedSlabBlockStateModel.Unbaked.CODEC);
            event.register(ClientRegistries.ITEM_MODEL_TYPE,
                           Slabs.MIXED_SLAB_ID,
                           () -> MixedSlabItemModel.Unbaked.CODEC);
            event.register(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE,
                           Slabs.MIXED_SLAB_ID,
                           () -> MixedSlabSpecialRenderer.Unbaked.CODEC);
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

        bus.addListener((RegisterTooltipAppendersEvent event) -> {
            event.registerComponentAppenderAfterAll(
                SlabsObjects.MIXED_SLAB_DATA, TooltipAppender.createComponentAppender(SlabsObjects.MIXED_SLAB_DATA));
        });
    }

    /*
    @SubscribeEvent
    public static void onPlayerLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!event.getLevel().isClientSide())
            return;

        // we only care about start or continue
        if ((event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START
            || event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD)
            && event.getLevel().getBlockState(event.getPos()).is(SlabsObjects.MIXED_SLAB_BLOCK)) {
            boolean topHalf = Slabs.lookingAtTopHalf((BlockHitResult)Minecraft.getInstance().hitResult, event.getPos());
            PlayerGameModeExtension gameModeExtension = (PlayerGameModeExtension)Minecraft.getInstance().gameMode;
            // assert gameModeExtension != null;
            //noinspection DataFlowIssue
            if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START
                || topHalf != gameModeExtension.slabs$isMiningSlabTopHalf())
                LoaderUtil.sendTargetSlabHalfPayload(topHalf); // send packet if start mining or if it changed
            //noinspection DataFlowIssue
            gameModeExtension.slabs$setMiningSlabTopHalf(topHalf);
        }
    }
    */
}

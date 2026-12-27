package net.anawesomguy.slabs.neo;

import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.block.MixedSlabBlock;
import net.anawesomguy.slabs.neo.block.NeoMixedSlabBlock;
import net.anawesomguy.slabs.neo.block.NeoMixedSlabBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public final class NeoLoaderUtil extends LoaderUtil {
    @Override
    public MixedSlabBlock createMixedSlabBlock(BlockBehaviour.Properties properties) {
        return new NeoMixedSlabBlock(properties);
    }

    @Override
    public CommonMixedSlabBlockEntity createMixedSlabBlockEntity(BlockPos pos, BlockState state) {
        return new NeoMixedSlabBlockEntity(pos, state);
    }

    @Override
    public void sendPayloadToTracking(ServerLevel level, ChunkPos chunkPos, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingChunk(level, chunkPos, payload);
    }

    // CLIENT ONLY BELOW //

    @Override
    @Nullable
    public CommonMixedSlabBlockEntity.BlockStatePair getMixedSlabData(BlockGetter level, BlockPos pos) {
        return level.getModelData(pos).get(NeoMixedSlabBlockEntity.MODEL_DATA_KEY);
    }

    @Override
    public void sendPayloadToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }
}

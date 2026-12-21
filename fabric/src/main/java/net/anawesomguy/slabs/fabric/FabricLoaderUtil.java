package net.anawesomguy.slabs.fabric;

import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.fabric.block.FabricMixedSlabBlockEntity;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class FabricLoaderUtil extends LoaderUtil {
    @Override
    public CommonMixedSlabBlockEntity createMixedSlabBlockEntity(BlockPos pos, BlockState state) {
        return new FabricMixedSlabBlockEntity(pos, state);
    }

    @Override
    public void sendPayloadToTracking(ServerLevel level, ChunkPos chunkPos, CustomPacketPayload payload) {
        Packet<?> packet = ServerPlayNetworking.createClientboundPacket(payload);
        for (ServerPlayer player : PlayerLookup.tracking(level, chunkPos))
            player.connection.send(packet);
    }

    // CLIENT ONLY BELOW //

    @Override
    @Nullable
    public CommonMixedSlabBlockEntity.BlockStatePair getMixedSlabData(BlockGetter level, BlockPos pos) {
        return level.getBlockEntityRenderData(pos) instanceof CommonMixedSlabBlockEntity.BlockStatePair pair ?
            pair :
            null;
    }

    @Override
    public void sendPayload(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }
}

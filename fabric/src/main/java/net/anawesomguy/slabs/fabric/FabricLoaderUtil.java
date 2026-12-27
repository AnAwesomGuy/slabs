package net.anawesomguy.slabs.fabric;

import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.block.MixedSlabBlockEntity;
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
    public MixedSlabBlockEntity createMixedSlabBlockEntity(BlockPos pos, BlockState state) {
        return new MixedSlabBlockEntity(pos, state);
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
    public MixedSlabBlockEntity.BlockStatePair getMixedSlabData(BlockGetter level, BlockPos pos) {
        return level.getBlockEntityRenderData(pos) instanceof MixedSlabBlockEntity.BlockStatePair pair
            ? pair
            : null;
    }

    @Override
    public void sendPayloadToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }
}

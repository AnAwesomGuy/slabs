package net.anawesomguy.slabs;

import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.block.MixedSlabBlock;
import net.anawesomguy.slabs.network.TargetSlabHalfServerboundPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

public abstract class LoaderUtil {
    private static LoaderUtil instance;

    public static LoaderUtil instance() {
        if (LoaderUtil.instance == null)
            throw new IllegalStateException();
        return LoaderUtil.instance;
    }

    @ApiStatus.Internal
    public static void setInstance(LoaderUtil instance) {
        LoaderUtil.instance = instance;
    }

    public MixedSlabBlock createMixedSlabBlock(BlockBehaviour.Properties properties) {
        return new MixedSlabBlock(properties);
    }

    public abstract CommonMixedSlabBlockEntity createMixedSlabBlockEntity(BlockPos pos, BlockState state);

    public abstract void sendPayloadToTracking(ServerLevel level, ChunkPos chunkPos, CustomPacketPayload payload);

    // STATIC HELPERS //

    // public static void sendTargetSlabHalfPayload(ServerLevel level, int id, boolean topHalf) {
    //     LoaderUtil.instance().sendPayloadToTracking(
    //         level,
    //         ChunkPos.containing(pos),
    //         new TargetSlabHalfClientboundPayload(topHalf, id)
    //     );
    // }

    // CLIENT ONLY BELOW //

    @Contract(pure = true)
    @Nullable
    public abstract CommonMixedSlabBlockEntity.BlockStatePair getMixedSlabData(BlockGetter level, BlockPos pos);

    public abstract void sendPayloadToServer(CustomPacketPayload payload);

    // STATIC HELPERS //

    public static void sendTargetSlabHalfPayload(boolean topHalf) {
        LoaderUtil.instance().sendPayloadToServer(new TargetSlabHalfServerboundPayload(topHalf));
    }
}

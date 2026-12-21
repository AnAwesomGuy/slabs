package net.anawesomguy.slabs.network;

import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/// Resets destroy progress for the player on the server side when received
public record TargetSlabHalfServerboundPayload(boolean topHalf) implements CustomPacketPayload {
    public static final String VERSION = "1";
    public static final Identifier ID = Slabs.id("c2s_target_half");
    public static final Type<TargetSlabHalfServerboundPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, TargetSlabHalfServerboundPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        TargetSlabHalfServerboundPayload::topHalf,
        TargetSlabHalfServerboundPayload::new
    );

    @Override
    public Type<TargetSlabHalfServerboundPayload> type() {
        return TYPE;
    }

    public void execute(ServerPlayer player) {
        ((PlayerGameModeExtension)player.gameMode).slabs$setMiningSlabTopHalf(this.topHalf);
    }
}

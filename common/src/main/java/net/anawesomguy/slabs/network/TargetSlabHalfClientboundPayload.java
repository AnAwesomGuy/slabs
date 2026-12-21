package net.anawesomguy.slabs.network;

import net.anawesomguy.slabs.Slabs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TargetSlabHalfClientboundPayload(boolean topHalf, int id) implements CustomPacketPayload {
    public static final Identifier ID = Slabs.id("s2c_target_half");
    public static final Type<TargetSlabHalfClientboundPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, TargetSlabHalfClientboundPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        TargetSlabHalfClientboundPayload::topHalf,
        ByteBufCodecs.VAR_INT,
        TargetSlabHalfClientboundPayload::id,
        TargetSlabHalfClientboundPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

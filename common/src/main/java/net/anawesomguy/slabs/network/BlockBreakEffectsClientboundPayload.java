package net.anawesomguy.slabs.network;

import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.client.SidedUtilClient;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record BlockBreakEffectsClientboundPayload(BlockState state, BlockPos pos, Direction destroyDirection,
                                                  boolean playSound) implements CustomPacketPayload {
    public static final Identifier ID = Slabs.id("c2s_break_prog");
    public static final CustomPacketPayload.Type<BlockBreakEffectsClientboundPayload> TYPE = new CustomPacketPayload.Type<>(
        ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, BlockBreakEffectsClientboundPayload> CODEC = new StreamCodec<>() {
        @Override
        public BlockBreakEffectsClientboundPayload decode(RegistryFriendlyByteBuf input) {
            BlockState state = Block.BLOCK_STATE_REGISTRY_STREAM_CODEC.decode(input);
            BlockPos pos = input.readBlockPos();
            int directionPlaySound = input.readByte();
            return new BlockBreakEffectsClientboundPayload(state,
                                                           pos,
                                                           Direction.from3DDataValue(directionPlaySound >>> 1),
                                                           (directionPlaySound & 1) == 1);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf output, BlockBreakEffectsClientboundPayload value) {
            Block.BLOCK_STATE_REGISTRY_STREAM_CODEC.encode(output, value.state());
            output.writeBlockPos(value.pos());
            output.writeByte((value.destroyDirection().get3DDataValue() << 1) | (value.playSound() ? 1 : 0));
        }
    };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void execute(ClientLevel level) {
        SidedUtilClient.addBreakingBlockEffects(level, state, pos, destroyDirection, playSound);
    }
}

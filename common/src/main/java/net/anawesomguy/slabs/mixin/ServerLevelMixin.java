package net.anawesomguy.slabs.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.anawesomguy.slabs.network.TargetSlabHalfClientboundPayload;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin extends Level /*implements ServerEntityGetter, WorldGenLevel*/ {
    // ignore this constructor
    @SuppressWarnings("DataFlowIssue")
    private ServerLevelMixin() {
        super(null, null, null, null, false, 0);
    }

    @Inject(method = "destroyBlockProgress", at = @At("HEAD"))
    private void initializeSlabHalfPacket(int id, BlockPos blockPos, int progress, CallbackInfo ci,
                                          @Share("targetHalfPacket") LocalRef<Packet<?>> targetHalfPacket) {
        if (this.getBlockState(blockPos).is(SlabsObjects.MIXED_SLAB_BLOCK)
            && this.getEntity(id) instanceof ServerPlayer player) {
            targetHalfPacket.set(
                new ClientboundCustomPayloadPacket(
                    new TargetSlabHalfClientboundPayload(
                        ((PlayerGameModeExtension)player.gameMode).slabs$isMiningSlabTopHalf(),
                        id
                    )));
        }
    }

    @Inject(method = "destroyBlockProgress", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private void sendSlabHalfPacket(int id, BlockPos blockPos, int progress, CallbackInfo ci,
                                    @Local ServerPlayer player,
                                    @Share("targetHalfPacket") LocalRef<Packet<?>> targetHalfPacket) {
        if (targetHalfPacket.get() != null)
            player.connection.send(targetHalfPacket.get());
    }
}

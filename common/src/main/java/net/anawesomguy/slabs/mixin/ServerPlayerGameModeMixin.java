package net.anawesomguy.slabs.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.anawesomguy.slabs.network.BlockBreakEffectsClientboundPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin implements PlayerGameModeExtension {
    @Shadow
    private Direction destroyDirection;

    @Unique
    private boolean slabs$miningSlabTopHalf;
    // @Unique
    // private boolean slabs$processedChange = true;

    @Override
    public void slabs$setMiningSlabTopHalf(boolean topHalf) {
        // if (this.slabs$miningSlabTopHalf != topHalf) {
        this.slabs$miningSlabTopHalf = topHalf;
        //     this.slabs$processedChange = false;
        // }
    }

    @Override
    public boolean slabs$isMiningSlabTopHalf() {
        return this.slabs$miningSlabTopHalf;
    }

    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;levelEvent(Lnet/minecraft/world/entity/Entity;ILnet/minecraft/core/BlockPos;I)V"))
    private boolean changeBreakingBlockEffectsState(ServerLevel level, Entity source, int type, BlockPos pos, int data) {
        if (!(level.getBlockEntity(pos) instanceof CommonMixedSlabBlockEntity mixedSlab))
            return true; // we don't care

        level.getServer()
             .getPlayerList()
             .broadcast(
                 null,
                 pos.getX(),
                 pos.getY(),
                 pos.getZ(),
                 64.0,
                 level.dimension(),
                 new ClientboundCustomPayloadPacket(new BlockBreakEffectsClientboundPayload(
                     slabs$miningSlabTopHalf ? mixedSlab.getTopState() : mixedSlab.getBottomState(),
                     pos,
                     this.destroyDirection,
                     type == LevelEvent.PARTICLES_AND_SOUND_DESTROY_PROGRESS // PARTICLES_AND_SOUND_DESTROY_PROGRESS = 2020, PARTICLES_SOUND_DESTROY_PROGRESS = 2019
                 ))
             );
        return false; // cancel
    }
}

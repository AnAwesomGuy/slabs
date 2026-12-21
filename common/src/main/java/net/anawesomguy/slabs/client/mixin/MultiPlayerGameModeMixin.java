package net.anawesomguy.slabs.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.client.SidedUtilClient;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin implements PlayerGameModeExtension {
    @Unique
    private boolean slabs$miningSlabTopHalf;
    @Unique
    private boolean slabs$processedChange = true;

    @Override
    public void slabs$setMiningSlabTopHalf(boolean topHalf) {
        if (topHalf != this.slabs$miningSlabTopHalf) {
            this.slabs$miningSlabTopHalf = topHalf;
            this.slabs$processedChange = false;
            LoaderUtil.sendTargetSlabHalfPayload(topHalf);
        }
    }

    @Override
    public boolean slabs$isMiningSlabTopHalf() {
        return this.slabs$miningSlabTopHalf;
    }

    @Inject(method = "sameDestroyTarget", at = @At("HEAD"), cancellable = true)
    private void notSameDestroyTargetIfLookingAtDifferentPartOfSlab(CallbackInfoReturnable<Boolean> cir) {
        if (!this.slabs$processedChange)
            cir.setReturnValue(false);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void processChangeOnTick(CallbackInfo ci) {
        this.slabs$processedChange = true;
    }

    @WrapWithCondition(method = "lambda$startDestroyBlock$1", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addBreakingBlockEffects(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)V"))
    private boolean changeBreakingBlockEffectsState(ClientLevel level, BlockPos pos, Direction direction, boolean playSound) {
        if (!(level.getBlockEntity(pos) instanceof CommonMixedSlabBlockEntity mixedSlab))
            return true; // we don't care

        SidedUtilClient.addBreakingBlockEffects(level,
                                                slabs$miningSlabTopHalf ? mixedSlab.getTopState() : mixedSlab.getBottomState(),
                                                pos, direction, playSound);
        return false; // cancel
    }
}

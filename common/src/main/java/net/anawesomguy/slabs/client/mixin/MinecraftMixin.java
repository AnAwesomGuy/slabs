package net.anawesomguy.slabs.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// implemented on Neo with events
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Shadow
    // @Nullable // commented out because it can't be null in the mixins here
    public MultiPlayerGameMode gameMode;

    @Shadow
    // @Nullable // commented out because it can't be null in the mixins here
    public ClientLevel level;

    @Inject(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;startDestroyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
    private void injectMiningSlabHalf(CallbackInfoReturnable<Boolean> cir, @Local BlockHitResult blockHit, @Local BlockPos pos) {
        slabs$updateMiningSlabHalf(blockHit, pos, true);
    }

    @Inject(method = "continueAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;continueDestroyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
    private void injectMiningSlabHalf(boolean down, CallbackInfo ci, @Local BlockHitResult blockHit, @Local BlockPos pos) {
        slabs$updateMiningSlabHalf(blockHit, pos, false);
    }

    @Unique
    private void slabs$updateMiningSlabHalf(BlockHitResult blockHit, BlockPos pos, boolean forceSync) {
        if (this.level.getBlockState(pos).is(SlabsObjects.MIXED_SLAB_BLOCK)) {
            boolean topHalf = Slabs.lookingAtTopHalf(blockHit, pos);
            PlayerGameModeExtension gameModeExtension = ((PlayerGameModeExtension)this.gameMode);
            if (forceSync || topHalf != gameModeExtension.slabs$isMiningSlabTopHalf())
                LoaderUtil.sendTargetSlabHalfPayload(topHalf); // send packet if forced or if it changed
            gameModeExtension.slabs$setMiningSlabTopHalf(topHalf);
        }
    }
}

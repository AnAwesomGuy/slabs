package net.anawesomguy.slabs.fabric.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
    // i also mixed into ServerPlayerGameMode for this
    // implemented on Neo with IBlockExtension#onDestroyedByPlayer
    @ModifyExpressionValue(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;createLegacyBlock()Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState replaceBrokenBlock(BlockState original, @Local(argsOnly = true) BlockPos pos, @Local Level level, @Local Block oldBlock) {
        return oldBlock == SlabsObjects.MIXED_SLAB_BLOCK
            && level.getBlockEntity(pos) instanceof CommonMixedSlabBlockEntity mixedSlab ?
            // replace with bottom if top was mined and replace with top if bottom was mined
            ((PlayerGameModeExtension)this).slabs$isMiningSlabTopHalf() ? mixedSlab.getBottomState() : mixedSlab.getTopState() :
            original;
    }
}

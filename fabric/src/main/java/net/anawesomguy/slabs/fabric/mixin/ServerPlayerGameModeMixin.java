package net.anawesomguy.slabs.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
    // i also mixed into MultiPlayerGameMode for this
    // implemented on Neo with IBlockExtension#onDestroyedByPlayer
    @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean replaceBrokenBlock(ServerLevel level, BlockPos pos, boolean movedByPiston /*= false*/, Operation<Boolean> original,
                                       @Local BlockEntity blockEntity) {
        return blockEntity instanceof CommonMixedSlabBlockEntity mixedSlab ?
            level.setBlock(pos, // replace with bottom if top was mined and replace with top if bottom was mined
                           ((PlayerGameModeExtension)this).slabs$isMiningSlabTopHalf() ? mixedSlab.getBottomState() : mixedSlab.getTopState(),
                           Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS | (movedByPiston ? Block.UPDATE_MOVE_BY_PISTON : 0)) :
            original.call(level, pos, movedByPiston);
    }
}

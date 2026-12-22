package net.anawesomguy.slabs.neo.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
    @ModifyArg(method = "destroyBlock", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayerGameMode;removeBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;ZLnet/minecraft/world/item/ItemStack;)Z"))
    private static BlockState changeRemoveBlockState(BlockState arg, @Local(name = "state") BlockState state) {
        return state.is(SlabsObjects.MIXED_SLAB_BLOCK) ? state : arg;
    }
}

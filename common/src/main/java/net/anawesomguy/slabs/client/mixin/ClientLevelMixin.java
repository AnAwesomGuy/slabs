package net.anawesomguy.slabs.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.ints.Int2BooleanArrayMap;
import it.unimi.dsi.fastutil.ints.Int2BooleanMap;
import net.anawesomguy.slabs.client.impl.ClientLevelAccessor;
import net.anawesomguy.slabs.impl.TargetedBlockDestructionProgress;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
abstract class ClientLevelMixin implements ClientLevelAccessor {
    @Shadow
    protected abstract void addBreakingParticles(BlockPos pos, Direction direction, BlockState blockState);

    @Shadow
    protected abstract void playBreakingSound(BlockPos pos, BlockState blockState);

    @Unique // this map should always have a size around like 0
    private final Int2BooleanMap slabs$destroyingSlabHalfById = new Int2BooleanArrayMap(20);

    @Override
    public void slabs$markMiningSlabHalf(int id, boolean topHalf) {
        slabs$destroyingSlabHalfById.put(id, topHalf);
    }

    @ModifyExpressionValue(method = "destroyBlockProgress", at = @At(value = "NEW", target = "(ILnet/minecraft/core/BlockPos;)Lnet/minecraft/server/level/BlockDestructionProgress;"))
    private BlockDestructionProgress modifyDestructionProgressForMixedSlabs(BlockDestructionProgress original, @Local(argsOnly = true, ordinal = 0) int id) {
        if (slabs$destroyingSlabHalfById.containsKey(id))
            return new TargetedBlockDestructionProgress(original.getId(),
                                                        original.getPos(),
                                                        slabs$destroyingSlabHalfById.remove(id));
        return original;
    }

    // @ModifyExpressionValue(method = "addBreakingBlockEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    // private BlockState changeBlockBreakingEffectState(BlockState original) {
    //     if (!original.is(SlabsObjects.MIXED_SLAB_BLOCK))
    //         return original;
    // }

    // ACCESSORS //


    @Override
    public void slabs$addBreakingParticles(BlockPos pos, Direction direction, BlockState blockState) {
        this.addBreakingParticles(pos, direction, blockState);
    }

    @Override
    public void slabs$playBreakingSound(BlockPos pos, BlockState blockState) {
        this.playBreakingSound(pos, blockState);
    }
}

package net.anawesomguy.slabs.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin extends Entity {
    @SuppressWarnings("DataFlowIssue")
    private LivingEntityMixin() {
        super(null, null);
    }

    @ModifyExpressionValue(method = "playBlockFallSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState changeBlockFallSoundState(BlockState original, @Local(name = "xx") int xx, @Local(name = "yy") int yy, @Local(name = "zz") int zz) {
        if (original.is(SlabsObjects.MIXED_SLAB_BLOCK) &&
            this.level().getBlockEntity(new BlockPos(xx, yy, zz)) instanceof CommonMixedSlabBlockEntity mixedSlab) {
            return mixedSlab.getTopState();
        }
        return original;
    }
}

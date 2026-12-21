package net.anawesomguy.slabs.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
abstract class EntityMixin {
    @Shadow
    public abstract Level level();

    @ModifyExpressionValue(method = "applyMovementEmissionAndPlaySound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState changeMovementEmissionAndPlaySoundState(BlockState original, @Local(name = "supportingPos") BlockPos supportingPos) {
        if (original.is(SlabsObjects.MIXED_SLAB_BLOCK) &&
            this.level().getBlockEntity(supportingPos) instanceof CommonMixedSlabBlockEntity mixedSlab) {
            return mixedSlab.getTopState();
        }
        return original;
    }

    @ModifyExpressionValue(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState changeEffectSoundState(BlockState original, @Local(name = "effectPos") BlockPos supportingPos) {
        if (original.is(SlabsObjects.MIXED_SLAB_BLOCK) &&
            this.level().getBlockEntity(supportingPos) instanceof CommonMixedSlabBlockEntity mixedSlab) {
            return mixedSlab.getTopState();
        }
        return original;
    }
}

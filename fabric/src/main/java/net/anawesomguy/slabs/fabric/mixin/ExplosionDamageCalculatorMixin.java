package net.anawesomguy.slabs.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.anawesomguy.slabs.block.MixedSlabBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ExplosionDamageCalculator.class)
abstract class ExplosionDamageCalculatorMixin {
    @ModifyExpressionValue(method = "getBlockExplosionResistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getExplosionResistance()F"))
    private float changeBlockExplosionResistance(float original, Explosion explosion, BlockGetter level, BlockPos pos, BlockState block, FluidState fluid) {
        return level.getBlockEntity(pos) instanceof MixedSlabBlockEntity mixedSlab
            ? Math.max(mixedSlab.getTopState().getBlock().getExplosionResistance(),
                       mixedSlab.getBottomState().getBlock().getExplosionResistance())
            : original;
    }
}

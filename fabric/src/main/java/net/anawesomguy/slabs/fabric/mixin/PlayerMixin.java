package net.anawesomguy.slabs.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
abstract class PlayerMixin extends Entity {
    @SuppressWarnings("DataFlowIssue")
    private PlayerMixin() {
        super(null, null);
    }

    @ModifyExpressionValue(method = "playStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState changePrimaryStepSoundState(BlockState original, @Local(name = "primaryStepSoundPos") BlockPos supportingPos) {
        if (original.is(SlabsObjects.MIXED_SLAB_BLOCK) &&
            this.level().getBlockEntity(supportingPos) instanceof CommonMixedSlabBlockEntity mixedSlab) {
            return mixedSlab.getTopState();
        }
        return original;
    }
}

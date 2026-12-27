package net.anawesomguy.slabs.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.anawesomguy.slabs.block.MixedSlabBlockEntity;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SlabBlock.class)
abstract class SlabBlockMixin {
    @ModifyExpressionValue(method = "canBeReplaced", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private boolean canStackDifferentSlabs(boolean original, BlockState state, BlockPlaceContext context,
                                           @Local ItemStack itemStack) {
        return original || // modifies the itemStack.is(this.asItem()) to be true if both items are simple slabs
            MixedSlabBlockEntity.isSimpleSlabBlock(state.getBlock())
                && itemStack.getItem() instanceof BlockItem blockItem
                && MixedSlabBlockEntity.isSimpleSlabBlock(blockItem.getBlock());
    }

    @Inject(method = "getStateForPlacement", at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/world/item/context/BlockPlaceContext;getLevel()Lnet/minecraft/world/level/Level;"), cancellable = true)
    private void changeStateForStack(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir,
                                     @Local BlockState replacedBlockState) {
        if (MixedSlabBlockEntity.isSimpleSlabBlock(replacedBlockState.getBlock())) {
            cir.setReturnValue(SlabsObjects.MIXED_SLAB_BLOCK.defaultBlockState());
        }
    }
}

package net.anawesomguy.slabs.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BlockItem.class)
abstract class BlockItemMixin {
    @Shadow
    public abstract Block getBlock();

    @WrapOperation(method = "placeBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean placeMixedSlab(Level level, BlockPos pos, BlockState newState, int flags, Operation<Boolean> original) {
        if (!newState.is(SlabsObjects.MIXED_SLAB_BLOCK))
            return original.call(level, pos, newState, flags);

        BlockState oldState = level.getBlockState(pos);
        boolean result = original.call(level, pos, newState, flags);
        if (!result ||
            !CommonMixedSlabBlockEntity.isSimpleSlabBlock(oldState.getBlock()) ||
            !(level.getBlockEntity(pos) instanceof CommonMixedSlabBlockEntity mixedSlab))
            return result;

        SlabType type = oldState.getValue(SlabBlock.TYPE);
        if (type == SlabType.TOP) {
            mixedSlab.setTopBlock(oldState.getBlock());
            mixedSlab.setBottomBlock(this.getBlock());
        } else {
            mixedSlab.setTopBlock(this.getBlock());
            mixedSlab.setBottomBlock(oldState.getBlock());
        }
        return true;
    }

    // modifies placedState right before the getSounds call
    @ModifyVariable(
        method = "place",
        name = "placedState",
        at = @At(value = "LOAD", ordinal = 4)
    )
    private BlockState correctStateForSounds(BlockState placedState, @Local(ordinal = 1) BlockPlaceContext updatedPlaceContext, @Local BlockPos blockPos) {
        if (placedState.is(SlabsObjects.MIXED_SLAB_BLOCK)
            && CommonMixedSlabBlockEntity.isSimpleSlabBlock(this.getBlock())) {
            Direction clickedFace = updatedPlaceContext.getClickedFace();
            if (clickedFace != Direction.DOWN
                && (clickedFace == Direction.UP || (updatedPlaceContext.getClickLocation().y - blockPos.getY()) <= 0.5)) {
                // clicked bottom of slab so it placed bottom half
                // bottom is already default
                return this.getBlock().defaultBlockState()/*.setValue(SlabBlock.TYPE, SlabType.BOTTOM)*/;
            } else { // clicked top of slab so it placed top half
                return this.getBlock().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
            }
        }
        return placedState;
    }
}

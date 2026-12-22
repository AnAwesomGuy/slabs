package net.anawesomguy.slabs.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.BidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.impl.TargetedBlockDestructionProgress;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Iterator;
import java.util.NavigableSet;
import java.util.SortedSet;

@Mixin(LevelExtractor.class)
abstract class LevelExtractorMixin {
    //TODO fix the block breaking overlay (it currently covers both slabs for some strange reason that i can't figure out)

    @Shadow // can't be null in the methods used
    private /*@Nullable*/ ClientLevel level;

    // @ModifyExpressionValue(method = "extractBlockDestroyAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    // private BlockState modifyBlockDestroyAnimationBlockShape(BlockState original, @Local BlockPos pos) {
    //     if (original.is(SlabsObjects.MIXED_SLAB_BLOCK)
    //         && this.minecraft.hitResult instanceof BlockHitResult hitResult
    //         && hitResult.getType() == HitResult.Type.BLOCK
    //         && pos.equals(hitResult.getBlockPos())) {
    //         CommonMixedSlabBlockEntity.BlockStatePair mixedSlab = LoaderUtil.instance()
    //                                                                         .getMixedSlabData(this.level, pos);
    //         if (mixedSlab != null)
    //             return SidedUtil.lookingAtTopHalf(hitResult, pos) ?
    //                 mixedSlab.top() :
    //                 mixedSlab.bottom();
    //     }
    //     return original;
    // }

    @ModifyExpressionValue(method = "extractBlockDestroyAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState changeMixedSlabBreakingAnimationBlockState(BlockState original, @Local(argsOnly = true) LevelRenderState levelRenderState, @Local BlockPos pos, @Local SortedSet<BlockDestructionProgress> progresses) {
        if (!original.is(SlabsObjects.MIXED_SLAB_BLOCK)
            || !(progresses.last() instanceof TargetedBlockDestructionProgress progress))
            return original;
        CommonMixedSlabBlockEntity.BlockStatePair mixedSlab = LoaderUtil.instance()
                                                                        .getMixedSlabData(this.level, pos);
        if (mixedSlab == null)
            return original;

        boolean topHalf = progress.topHalf;
        if (progresses.size() == 2) { // fast path for only 2 things
            if (progresses.first() instanceof TargetedBlockDestructionProgress other && other.topHalf != topHalf)
                levelRenderState.blockBreakingRenderStates.add(
                    new BlockBreakingRenderState(pos,
                                                 topHalf ? mixedSlab.bottom() : mixedSlab.top(), // other.topHalf == !topHalf
                                                 other.getProgress()));
        } else if (progresses.size() > 2) {
            // FANCY CODE TO GET THE REVERSE (DESCENDING) ITERATOR (probably unnecessary but whatever)
            Iterator<BlockDestructionProgress> reverseItr;
            if (progresses instanceof NavigableSet<BlockDestructionProgress> navigableSet) {
                reverseItr = navigableSet.descendingIterator();
            } else if (progresses instanceof ObjectSortedSet<BlockDestructionProgress> objectSortedSet) {
                BidirectionalIterator<BlockDestructionProgress> _itr = objectSortedSet.iterator(progress);
                reverseItr = new Iterator<>() {
                    @Override
                    public boolean hasNext() {
                        return _itr.hasPrevious();
                    }

                    @Override
                    public BlockDestructionProgress next() {
                        return _itr.previous();
                    }
                };
            } else
                reverseItr = progresses.reversed().iterator();
            // FANCY CODE END
            reverseItr.next();
            while (reverseItr.hasNext()) {
                if (reverseItr.next() instanceof TargetedBlockDestructionProgress other && other.topHalf != topHalf) {
                    levelRenderState.blockBreakingRenderStates.add(
                        new BlockBreakingRenderState(pos,
                                                     topHalf ? mixedSlab.bottom() : mixedSlab.top(), // other.topHalf == !topHalf
                                                     other.getProgress()));
                    break;
                }
            }
        }
        return topHalf ? mixedSlab.top() : mixedSlab.bottom();
    }

    @WrapOperation(method = "extractBlockOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private VoxelShape changeShapeForMixedSlabs(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, Operation<VoxelShape> original, @Local BlockHitResult hitResult) {
        if (state.is(SlabsObjects.MIXED_SLAB_BLOCK)) {
            CommonMixedSlabBlockEntity.BlockStatePair mixedSlab = LoaderUtil.instance().getMixedSlabData(level, pos);
            if (mixedSlab != null)
                state = Slabs.lookingAtTopHalf(hitResult, pos) ?
                    mixedSlab.top() :
                    mixedSlab.bottom();
        }
        return original.call(state, level, pos, context);
    }
}

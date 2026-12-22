package net.anawesomguy.slabs.block;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.SidedUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

// see NeoMixedSlabBlock
public class MixedSlabBlock extends Block implements EntityBlock {
    //TODO make explosions affect the top and bottom of slabs independently
    //TODO proper explosion resistances

    public MixedSlabBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return LoaderUtil.instance().createMixedSlabBlockEntity(worldPosition, blockState);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    // @Override
    // protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    //     if (!(context instanceof EntityCollisionContext entityContext) || entityContext.getEntity() == null)
    //         return Shapes.block();
    //
    //     Boolean topHalf = SidedUtil.lookingAtTopHalf(entityContext.getEntity());
    //     if (topHalf == null || !(level.getBlockEntity(pos) instanceof CommonMixedSlabBlockEntity mixedSlab))
    //         return Shapes.block();
    //
    //     return (topHalf ?
    //         mixedSlab.getTopState() :
    //         mixedSlab.getBottomState()
    //     ).getShape(level, pos, context);
    // }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        // the thing is this should probably not be called
        // because of my mixins to the server block mining handler

        PlayerGameModeExtension data = SidedUtil.instance().getGameModeExtension(player);
        if (data != null)
            if (level.getBlockEntity(pos) instanceof CommonMixedSlabBlockEntity mixedSlab) {
                return (data.slabs$isMiningSlabTopHalf() ?
                    mixedSlab.getTopState() :
                    mixedSlab.getBottomState()
                ).getDestroyProgress(player, level, pos);
            } else
                Slabs.LOGGER.warn("getDestroyProgress: Strange block entity at [{}]", pos.toShortString());

        return 0F;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        PlayerGameModeExtension data = SidedUtil.instance().getGameModeExtension(player);
        if (data != null)
            if (level.getBlockEntity(pos) instanceof CommonMixedSlabBlockEntity mixedSlab) {
                boolean top = data.slabs$isMiningSlabTopHalf();
                // mixedSlab.finalTargetingTopHalf = top;
                state = (top ? mixedSlab.getTopState() : mixedSlab.getBottomState());
                return state.getBlock().playerWillDestroy(level, pos, state, player);
            } else
                Slabs.LOGGER.warn("playerWillDestroy: Strange block entity at [{}]", pos.toShortString());

        return super.playerWillDestroy(level, pos, state, player);
    }

    // check *PlayerGameModeMixin instead
    // @Override
    // public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack destroyedWith) {
    //     if (blockEntity instanceof CommonMixedSlabBlockEntity mixedSlab) {
    //         if (((PlayerGameModeExtension)player.gameMode).slabs$isMiningSlabTopHalf()) {
    //             state = mixedSlab.getTopState();
    //             // replace with bottom cuz the top was mined
    //             level.setBlock(pos, mixedSlab.getBottomState(), Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS);
    //         } else {
    //             state = mixedSlab.getBottomState();
    //             // replace with top cuz the bottom was mined
    //             level.setBlock(pos, mixedSlab.getTopState(), Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS);
    //         }
    //     }
    //     super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);
    // }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof CommonMixedSlabBlockEntity slab) {
            Entity breaker = params.getOptionalParameter(LootContextParams.THIS_ENTITY);
            if (breaker instanceof LivingEntity) {
                Boolean topHalf = breaker instanceof ServerPlayer player ?
                    Boolean.valueOf(((PlayerGameModeExtension)player.gameMode).slabs$isMiningSlabTopHalf()) :
                    Slabs.lookingAtTopHalf(breaker);
                if (topHalf != null)
                    if (topHalf) {
                        // mined top half, replace with bottom
                        params.getLevel().setBlockAndUpdate(slab.getBlockPos(), slab.getBottomState());
                        return slab.getTopState().getDrops(params);
                    } else {
                        // mined bottom half, replace with top
                        params.getLevel().setBlockAndUpdate(slab.getBlockPos(), slab.getTopState());
                        return slab.getBottomState().getDrops(params);
                    }
            }

            // not sure which half was mined so just drop both halves
            List<ItemStack> topDrops = slab.getTopState().getDrops(params);
            List<ItemStack> bottomDrops = slab.getBottomState().getDrops(params);
            if (topDrops instanceof ObjectArrayList<ItemStack> || topDrops instanceof ArrayList<ItemStack>) {
                topDrops.addAll(bottomDrops);
                return topDrops;
            } else if (bottomDrops instanceof ObjectArrayList<ItemStack> || bottomDrops instanceof ArrayList<ItemStack>) {
                bottomDrops.addAll(topDrops);
                return bottomDrops;
            }

            List<ItemStack> both = new ObjectArrayList<>(topDrops.size() + bottomDrops.size());
            both.addAll(topDrops);
            both.addAll(bottomDrops);
            return both;
        }

        return super.getDrops(state, params);
    }

    @Override
    @SuppressWarnings({"unchecked", "RedundantCast"})
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState blockState, BlockEntityType<T> type) {
        return type == SlabsObjects.MIXED_SLAB_BLOCK_TYPE ?
            (BlockEntityTicker<T>)(BlockEntityTicker<CommonMixedSlabBlockEntity>)
                (level, pos, _, entity) -> entity.tick(level, pos) :
            null;
    }
}

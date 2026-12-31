package net.anawesomguy.slabs.neo.block;

import net.anawesomguy.slabs.SidedUtil;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.block.MixedSlabBlock;
import net.anawesomguy.slabs.block.MixedSlabBlockEntity;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

// this stuff is implemented in Fabric with mixins
public class NeoMixedSlabBlock extends MixedSlabBlock {
    public NeoMixedSlabBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MixedSlabBlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new NeoMixedSlabBlockEntity(worldPosition, blockState);
    }

    @Override
    protected void playSounds(Level level, BlockPos pos, @Nullable LivingEntity by, MixedSlabBlockEntity mixedSlab) {
        BlockSoundSet bottomSounds = mixedSlab.getBottomState().getSounds(level, pos, by);
        if (bottomSounds.placeSound().isPresent())
            level.playSound(by,
                            pos,
                            bottomSounds.placeSound().get(),
                            SoundSource.BLOCKS,
                            (bottomSounds.volume() + 1.0F) / 2.0F,
                            bottomSounds.pitch() * 0.8F);
    }

    // NEOFORGE SPECIFIC (see IBlockExtension) //

    // implemented on Fabric with ExplosionDamageCalculatorMixin
    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        return level.getBlockEntity(pos) instanceof MixedSlabBlockEntity mixedSlab
            ? Math.max(mixedSlab.getTopState().getExplosionResistance(level, pos, explosion),
                       mixedSlab.getBottomState().getExplosionResistance(level, pos, explosion))
            : super.getExplosionResistance(state, level, pos, explosion);
    }

    // not implemented on Fabric right now
    @Override
    public boolean hasDynamicLightEmission(BlockState state) {
        return true;
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MixedSlabBlockEntity mixedSlab
            ? Math.max(mixedSlab.getTopState().getLightEmission(level, pos),
                       mixedSlab.getBottomState().getLightEmission(level, pos))
            : super.getLightEmission(state, level, pos);
    }

    // implemented on Fabric with PlayerPickItemEvents.BLOCK
    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        if (includeData) // components are added for me in ServerGamePacketListenerImpl#handlePickItemFromBlock
            return SlabsObjects.MIXED_SLAB_BLOCK_ITEM.getDefaultInstance();

        if (level.getBlockEntity(pos) instanceof MixedSlabBlockEntity mixedSlab) {
            // can't use the player game mode extension thing because that is only updated on block left click
            Boolean topHalf = Slabs.lookingAtTopHalf(player);
            if (topHalf != null)
                return (topHalf ?
                    mixedSlab.getTopState() :
                    mixedSlab.getBottomState()
                ).getCloneItemStack(pos, level, false, player);
        } else
            Slabs.LOGGER.warn("getCloneItemStack: Strange block entity at [{}]", pos.toShortString());

        return ItemStack.EMPTY;
    }

    /*
    // @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return level.getBlockEntity(pos) instanceof CommonMixedSlabBlockEntity mixedSlab ?
            mixedSlab.getTopState().getSoundType() :
            state.getSoundType();
    }
    */

    @Override
    public Optional<ResourceKey<BlockSoundSet>> getSounds(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        // BlockSoundSet has break, step, place, hit, and fall sounds
        // breakSound is dealt with in MixedSlabBlock#playerWillDestroy by replacing the state that the sound comes from
        // placeSound is overridden in BlockItemMixin
        // hitSound is called in ClientLevel#addBreakingBlockEffects, and we redirect that with a custom payload and stuff (see BlockBreakEffectsClientboundPayload)
        // only step and fall sounds are left, so we just always give the top state's sound because you step and fall on the top

        // for Fabric, EntityMixin deals with the step sounds and LivingEntityMixin deals with the fall sounds
        return level.getBlockEntity(pos) instanceof MixedSlabBlockEntity mixedSlab
            ? mixedSlab.getTopState().getSoundsKey(level, pos, entity) // steal sounds from the top most of the time
            : super.getSounds(state, level, pos, entity);
    }

    // on Neo, #onDestroyedByPlayer is called on the state returned by #playerWillDestroy, so I need a mixin, see .neo.mixin.ServerPlayerGameModeMixin

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack toolStack, boolean willHarvest, FluidState fluid) {
        PlayerGameModeExtension data = SidedUtil.instance().getGameModeExtension(player);
        BlockState newState = null;

        if (data != null)
            if (level.getBlockEntity(pos) instanceof MixedSlabBlockEntity mixedSlab) {
                // replace with bottom if top was mined and replace with top if bottom was mined
                newState = data.slabs$isMiningSlabTopHalf() ? mixedSlab.getBottomState() : mixedSlab.getTopState();
            } else
                Slabs.LOGGER.warn("onDestroyedByPlayer: Strange block entity at [{}]", pos.toShortString());

        return level.setBlock(pos, newState == null ? fluid.createLegacyBlock() : newState,
                              level.isClientSide() ? (UPDATE_NEIGHBORS | UPDATE_CLIENTS | UPDATE_IMMEDIATE) : (UPDATE_NEIGHBORS | UPDATE_CLIENTS));
        // flags = 11 if client, 3 if not
    }
}

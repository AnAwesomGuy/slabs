package net.anawesomguy.slabs.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

// implemented loader-side in NeoMixedSlabBlockEntity and FabricMixedSlabBlockEntity
public abstract class CommonMixedSlabBlockEntity extends BlockEntity {
    public static boolean isSimpleSlabBlock(Block block) {
        return block.getClass() == SlabBlock.class;
    }

    // default state of slab is bottom
    protected static final Codec<Block> SLAB_BLOCK_CODEC =
        BuiltInRegistries.BLOCK.byNameCodec()
                               .validate(block -> block.defaultBlockState().isAir() || isSimpleSlabBlock(block) ?
                                   DataResult.success(block) :
                                   DataResult.error(
                                       () -> block + " isn't a simple SlabBlock! type: " + block.getClass())
                               );

    @NotNull
    protected BlockState topState = Blocks.AIR.defaultBlockState();
    @NotNull
    protected BlockState bottomState = Blocks.AIR.defaultBlockState();

    // @ApiStatus.Internal
    // public Boolean finalTargetingTopHalf;

    public CommonMixedSlabBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(SlabsObjects.MIXED_SLAB_BLOCK_TYPE, worldPosition, blockState);
    }

    @NotNull
    public BlockState getTopState() {
        return this.topState;
    }

    @NotNull
    public BlockState getBottomState() {
        return this.bottomState;
    }

    public void setTopBlock(@NotNull Block block) {
        if (isSimpleSlabBlock(block)) {
            this.topState = block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        } else if (block.defaultBlockState().isAir())
            this.topState = Blocks.AIR.defaultBlockState();
    }

    public void setBottomBlock(@NotNull Block block) {
        if (isSimpleSlabBlock(block)) {
            this.bottomState = block.defaultBlockState();
        } else if (block.defaultBlockState().isAir())
            this.topState = Blocks.AIR.defaultBlockState();
    }

    // SERIALIZATION //

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.store("top", SLAB_BLOCK_CODEC, this.topState.getBlock());
        output.store("bottom", SLAB_BLOCK_CODEC, this.bottomState.getBlock());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        input.read("top", SLAB_BLOCK_CODEC).ifPresent(this::setTopBlock);
        input.read("bottom", SLAB_BLOCK_CODEC).ifPresent(this::setBottomBlock);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);

        output.discard("top");
        output.discard("bottom");
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // can't use preRemoveSideEffects because that is only run on the server, so if put this code in there, the block will flash on the client which is like ugly
    // @Override
    // public void setRemoved() {
    //     super.setRemoved();
    //
    //     if (this.level == null || this.finalTargetingTopHalf == null)
    //         return;
    //
    //     this.level.setBlock(this.worldPosition,
    //                         this.finalTargetingTopHalf ? this.bottomState : this.topState,
    //                         Block.UPDATE_CLIENTS /*| Block.UPDATE_SUPPRESS_DROPS*/ | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS);
    //     this.finalTargetingTopHalf = null;
    // }

    // OTHER STUFF //

    public void tick(Level level, BlockPos pos) {
        // if (this.finalTargetingTopHalf != null) {
        //     this.finalTargetingTopHalf = null;
        //     Slabs.LOGGER.error("I thought [{}] was being removed!", pos);
        // }

        if (this.topState.isAir())
            level.setBlock(pos, this.bottomState, Block.UPDATE_NONE);
        else if (this.bottomState.isAir())
            level.setBlock(pos, this.topState, Block.UPDATE_NONE);
    }

    // used in model data for loader-side
    public record BlockStatePair(BlockState top, BlockState bottom) {
    }
}

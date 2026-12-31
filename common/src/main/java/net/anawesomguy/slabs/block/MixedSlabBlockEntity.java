package net.anawesomguy.slabs.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.anawesomguy.slabs.Slabs;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

// implemented on Neo in NeoMixedSlabBlockEntity, Fabric just uses this class directly (getRenderData)
public /*abstract*/ class MixedSlabBlockEntity extends BlockEntity {
    public static boolean isSimpleSlabBlock(Block block) {
        return block.getClass() == SlabBlock.class;
    }

    // default state of slab is bottom
    protected static final Codec<Block> SLAB_BLOCK_CODEC =
        BuiltInRegistries.BLOCK.byNameCodec()
                               .validate(block -> /*block.defaultBlockState().isAir() || */isSimpleSlabBlock(block) ?
                                   DataResult.success(block) :
                                   DataResult.error(
                                       () -> block + " isn't a simple SlabBlock! type: " + block.getClass())
                               );

    @NotNull
    protected BlockState topState = Blocks.AIR.defaultBlockState();
    @NotNull
    protected BlockState bottomState = Blocks.AIR.defaultBlockState();

    public MixedSlabBlockEntity(BlockPos worldPosition, BlockState blockState) {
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
        } else if (block.defaultBlockState().isAir()) {
            this.topState = Blocks.AIR.defaultBlockState();
        } else
            Slabs.LOGGER.error("setTopBlock: invalid top block {}", block);
    }

    public void setBottomBlock(@NotNull Block block) {
        if (isSimpleSlabBlock(block)) {
            this.bottomState = block.defaultBlockState()/*.setValue(SlabBlock.TYPE, SlabType.BOTTOM)*/;
        } else if (block.defaultBlockState().isAir()) {
            this.topState = Blocks.AIR.defaultBlockState();
        } else
            Slabs.LOGGER.error("setBottomBlock: invalid bottom block {}", block);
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

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);

        components.set(SlabsObjects.MIXED_SLAB_DATA, getBlockStateData());
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);

        BlockStatePair data = components.get(SlabsObjects.MIXED_SLAB_DATA);
        if (data != null) {
            this.setTopBlock(data.top().getBlock());
            this.setBottomBlock(data.bottom().getBlock());
        }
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

    // OTHER STUFF //

    public void tick(Level level, BlockPos pos) {
        if (this.topState.isAir())
            level.setBlock(pos, this.bottomState, Block.UPDATE_NONE);
        else if (this.bottomState.isAir())
            level.setBlock(pos, this.topState, Block.UPDATE_NONE);
    }

    protected BlockStatePair getBlockStateData() {
        return new BlockStatePair(this.topState, this.bottomState);
    }

    // @Override // for Fabric!! (returns Object because common is compiled separately now, so if it returns BlockStatePair, it will not override the getRenderData because that is declared with Object)
    public Object getRenderData() {
        return this.getBlockStateData();
    }

    // used in a lot of places: model render data (loader-side), data components
    public record BlockStatePair(@NotNull BlockState top, @NotNull BlockState bottom) implements TooltipProvider {
        public static final Codec<BlockStatePair> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SLAB_BLOCK_CODEC.fieldOf("top")
                            .xmap(block -> block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP),
                                  BlockBehaviour.BlockStateBase::getBlock)
                            .forGetter(BlockStatePair::top),
            SLAB_BLOCK_CODEC.fieldOf("bottom")
                            .xmap(Block::defaultBlockState/*.setValue(SlabBlock.TYPE, SlabType.BOTTOM)*/,
                                  BlockBehaviour.BlockStateBase::getBlock)
                            .forGetter(BlockStatePair::bottom)
        ).apply(instance, BlockStatePair::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, BlockStatePair> STREAM_CODEC =
            StreamCodec.composite(Block.BLOCK_STATE_REGISTRY_STREAM_CODEC, BlockStatePair::top,
                                  Block.BLOCK_STATE_REGISTRY_STREAM_CODEC, BlockStatePair::bottom,
                                  BlockStatePair::new);

        @Override
        public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
            consumer.accept(Component.translatable("block.slabs.mixed_slab.top", top.getBlock().getName()));
            consumer.accept(Component.translatable("block.slabs.mixed_slab.bottom", bottom.getBlock().getName()));

        }
    }
}

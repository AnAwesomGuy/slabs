package net.anawesomguy.slabs.client.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelSet;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.BlockStateModelWrapper;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

// for the BlockItem
public class MixedSlabSpecialRenderer implements SpecialModelRenderer<CommonMixedSlabBlockEntity.BlockStatePair> {
    protected static final ThreadLocal<BlockModelRenderState> RENDER_STATES =
        ThreadLocal.withInitial(BlockModelRenderState::new);
    protected static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();


    protected final BlockModelSet models;
    protected final BlockModel missingModel;

    public MixedSlabSpecialRenderer(BlockModelSet modelSet, BlockModel missingModel) {
        this.models = modelSet;
        this.missingModel = missingModel;
    }

    @Override
    public void submit(CommonMixedSlabBlockEntity.@Nullable BlockStatePair data, PoseStack poseStack, SubmitNodeCollector nodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        // ignores foil bc idk how to make it not
        BlockModelRenderState renderState = RENDER_STATES.get();
        if (data == null) {
            // using missing model (stone was just some random block i picked)
            this.missingModel.update(renderState, Blocks.STONE.defaultBlockState(), BLOCK_DISPLAY_CONTEXT, 0L);
        } else {
            // see BlockModelResolver#update
            BlockState top = data.top();
            BlockState bottom = data.bottom();
            this.models.get(top)
                       .update(renderState, top, BLOCK_DISPLAY_CONTEXT, 42L);
            this.models.get(bottom)
                       .update(renderState, bottom, BLOCK_DISPLAY_CONTEXT, 42L);
            renderState.blockLightCoords = top.emissiveRendering() || bottom.emissiveRendering()
                ? 0xf000f0
                : LightCoordsUtil.pack(Math.max(top.getLightEmission(), bottom.getLightEmission()), 0);
        }
        renderState.submit(poseStack, nodeCollector, lightCoords, overlayCoords, outlineColor);
        renderState.clear();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        // TODO idk what this is
    }

    @Override
    public CommonMixedSlabBlockEntity.@Nullable BlockStatePair extractArgument(ItemStack stack) {
        return stack.get(SlabsObjects.MIXED_SLAB_DATA);
    }

    public static class Unbaked implements SpecialModelRenderer.Unbaked<CommonMixedSlabBlockEntity.BlockStatePair> {
        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(INSTANCE);

        private Unbaked() {
        }

        @Override
        @Nullable
        public MixedSlabSpecialRenderer bake(BakingContext context) {
            ModelManager modelManager = Minecraft.getInstance().getModelManager();
            return new MixedSlabSpecialRenderer(
                modelManager.getBlockModelSet(),
                context instanceof BlockModel.BakingContext ?
                    ((BlockModel.BakingContext)context).missingBlockModel() :
                    new BlockStateModelWrapper(modelManager.getBlockStateModelSet().missingModel(),
                                               List.of(),
                                               new Matrix4f())
            );
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}

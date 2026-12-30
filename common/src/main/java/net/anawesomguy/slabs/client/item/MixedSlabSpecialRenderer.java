package net.anawesomguy.slabs.client.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.anawesomguy.slabs.block.MixedSlabBlockEntity;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

// for the BlockItem
// TODO make one that uses loader-specific rendering APIs for better compatability (very low priority cuz this already works!!!)
public class MixedSlabSpecialRenderer implements SpecialModelRenderer<MixedSlabBlockEntity.BlockStatePair> {
    @SuppressWarnings("deprecation")
    protected final RandomSource random = RandomSource.createThreadSafe();

    @Override
    public void submit(MixedSlabBlockEntity.@Nullable BlockStatePair data, PoseStack poseStack, SubmitNodeCollector nodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        BlockStateModelSet blockStateModels = Minecraft.getInstance().getModelManager().getBlockStateModelSet();

        RenderType renderType;
        List<BlockStateModelPart> modelParts = new ArrayList<>(2);
        if (data == null) {
            // using missing model
            blockStateModels.missingModel().collectParts(this.random, modelParts);
            renderType = Sheets.cutoutBlockItemSheet();
        } else {
            // see BlockModelResolver#update
            BlockState top = data.top();
            BlockState bottom = data.bottom();
            BlockStateModel topModel = blockStateModels.get(top);
            BlockStateModel bottomModel = blockStateModels.get(bottom);

            if (topModel.hasMaterialFlag(BakedQuad.FLAG_TRANSLUCENT)
                || bottomModel.hasMaterialFlag(BakedQuad.FLAG_TRANSLUCENT)) {
                renderType = hasFoil ? Sheets.translucentBlockItemGlintSheet() : Sheets.translucentBlockItemSheet();
            } else
                renderType = hasFoil ? Sheets.cutoutBlockItemGlintSheet() : Sheets.cutoutBlockItemSheet();

            lightCoords = LightCoordsUtil.lightCoordsWithEmission(
                lightCoords,
                top.emissiveRendering() || bottom.emissiveRendering()
                    ? 15
                    : Math.max(top.getLightEmission(), bottom.getLightEmission())
            );

            topModel.collectParts(this.random, modelParts);
            bottomModel.collectParts(this.random, modelParts);
        }
        nodeCollector.submitBlockModel(poseStack, renderType, modelParts, BlockModelRenderState.EMPTY_TINTS,
                                       lightCoords, overlayCoords, outlineColor);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0.0F, 0.0F, 0.0F));
        output.accept(new Vector3f(1.0F, 0.0F, 0.0F));
        output.accept(new Vector3f(1.0F, 1.0F, 0.0F));
        output.accept(new Vector3f(1.0F, 1.0F, 1.0F));
        output.accept(new Vector3f(0.0F, 1.0F, 0.0F));
        output.accept(new Vector3f(0.0F, 1.0F, 1.0F));
        output.accept(new Vector3f(0.0F, 0.0F, 1.0F));
        output.accept(new Vector3f(1.0F, 0.0F, 0.0F));
    }

    @Override
    public MixedSlabBlockEntity.@Nullable BlockStatePair extractArgument(ItemStack stack) {
        return stack.get(SlabsObjects.MIXED_SLAB_DATA);
    }

    public static class Unbaked implements SpecialModelRenderer.Unbaked<MixedSlabBlockEntity.BlockStatePair> {
        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(INSTANCE);

        private Unbaked() {
        }

        @Override
        @Nullable
        public MixedSlabSpecialRenderer bake(BakingContext context) {
            return new MixedSlabSpecialRenderer();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}

package net.anawesomguy.slabs.client.block;

import com.mojang.serialization.MapCodec;
import net.anawesomguy.slabs.LoaderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

// implemented loader-side in NeoMixedSlabBlockStateModel and FabricMixedSlabBlockStateModel
@SuppressWarnings("RedundantSuppression")
public abstract class CommonMixedSlabBlockStateModel implements BlockStateModel {
    // protected final ModelBaker baker;
    protected final BlockStateModelPart missingModel;
    private BlockStateModelSet blockStateModels;

    public CommonMixedSlabBlockStateModel(ModelBaker baker) {
        // this.baker = baker;
        this.missingModel = baker.missingBlockModelPart();
    }

    // BAD VANILLA METHODS because we don't have any context about the block in these methods so they just return a default value //

    @SuppressWarnings("deprecation")
    @Override
    public Material.Baked particleMaterial() {
        return missingModel.particleMaterial();
    }

    @SuppressWarnings("deprecation")
    @Override
    @BakedQuad.MaterialFlags
    public int materialFlags() {
        return 0;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(this.missingModel);
    }

    // these methods exist in both NeoForge's BlockStateModelExtension AND Fabric's FabricBlockStateModel //

    // @Override
    @SuppressWarnings({"unused", "MethodMayBeStatic"})
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return LoaderUtil.instance().getMixedSlabData(level, pos);
    }

    // @Override
    public abstract Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state);

    // @Override // for neoforge, fabric has RandomSource
    // public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state);

    // @Override // for fabric, neoforge version has no RandomSource
    // public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random);

    // defers the getBlockStateModelSet because when this is constructed, the model manager doesn't exist yet
    protected final BlockStateModelSet getBlockStateModels() {
        if (this.blockStateModels == null)
            this.blockStateModels = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        return this.blockStateModels;
    }

    public static abstract class Unbaked implements BlockStateModel.Unbaked {
        @Override
        public abstract BlockStateModel bake(ModelBaker modelBakery);

        @Override
        public void resolveDependencies(Resolver resolver) {
            // it's a dynamic model, no dependencies on baking
        }

        // implement this for Fabric Rendering API and NeoForge's CustomUnbakedBlockStateModel
        // should a MapCodec.unit(INSTANCE)
        // @Override
        public abstract MapCodec<? extends CommonMixedSlabBlockStateModel.Unbaked> codec();
    }
}

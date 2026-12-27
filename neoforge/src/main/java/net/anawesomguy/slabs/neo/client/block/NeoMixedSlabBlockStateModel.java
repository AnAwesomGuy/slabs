package net.anawesomguy.slabs.neo.client.block;

import com.mojang.serialization.MapCodec;
import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.client.block.CommonMixedSlabBlockStateModel;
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
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import java.util.List;

public class NeoMixedSlabBlockStateModel extends CommonMixedSlabBlockStateModel {
    public NeoMixedSlabBlockStateModel(ModelBaker baker) {
        super(baker);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
        CommonMixedSlabBlockEntity.BlockStatePair modelData = LoaderUtil.instance().getMixedSlabData(level, pos);
        if (modelData == null) {
            output.add(this.missingModel);
            return;
        }

        //TODO somehow cull the bottom face of the top slab and the top face of the bottom slab (Fabric can do this with a cull test but there isn't anything for Neo)
        BlockStateModelSet models = this.getBlockStateModels();
        models.get(modelData.top()).collectParts(level, pos, state, random, output);
        models.get(modelData.bottom()).collectParts(level, pos, state, random, output);
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        CommonMixedSlabBlockEntity.BlockStatePair modelData = LoaderUtil.instance().getMixedSlabData(level, pos);
        if (modelData == null)
            return this.missingModel.particleMaterial();
        return this.getBlockStateModels().get(modelData.top()).particleMaterial(level, pos, state);
    }

    @Override
    @BakedQuad.MaterialFlags
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        CommonMixedSlabBlockEntity.BlockStatePair modelData = LoaderUtil.instance().getMixedSlabData(level, pos);
        if (modelData == null)
            return 0;
        BlockStateModelSet models = this.getBlockStateModels();
        return models.get(modelData.top()).materialFlags(level, pos, state) |
            models.get(modelData.bottom()).materialFlags(level, pos, state);
    }

    public static class Unbaked extends CommonMixedSlabBlockStateModel.Unbaked implements CustomUnbakedBlockStateModel {
        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<? extends Unbaked> CODEC = MapCodec.unit(INSTANCE);

        private Unbaked() {
        }

        @Override
        public BlockStateModel bake(ModelBaker modelBakery) {
            return new NeoMixedSlabBlockStateModel(modelBakery);
        }

        @Override
        public MapCodec<? extends Unbaked> codec() {
            return CODEC;
        }
    }
}

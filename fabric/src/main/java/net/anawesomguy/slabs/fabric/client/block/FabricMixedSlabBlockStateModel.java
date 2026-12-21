package net.anawesomguy.slabs.fabric.client.block;

import com.mojang.serialization.MapCodec;
import net.anawesomguy.slabs.LoaderUtil;
import net.anawesomguy.slabs.block.CommonMixedSlabBlockEntity;
import net.anawesomguy.slabs.client.block.CommonMixedSlabBlockStateModel;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class FabricMixedSlabBlockStateModel extends CommonMixedSlabBlockStateModel {
    public FabricMixedSlabBlockStateModel(ModelBaker baker) {
        super(baker);
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest) {
        CommonMixedSlabBlockEntity.BlockStatePair modelData = LoaderUtil.instance().getMixedSlabData(level, pos);
        if (modelData == null) {
            this.missingModel.emitQuads(emitter, cullTest);
            return;
        }

        BlockStateModelSet models = this.getBlockStateModels();
        // cull bottom face for top slab
        models.get(modelData.top())
              .emitQuads(emitter, level, pos, state, random, /*cullTest.or*/(d -> d == Direction.DOWN));
        // cull top face for bottom slab
        models.get(modelData.bottom())
              .emitQuads(emitter, level, pos, state, random, /*cullTest.or*/(d -> d == Direction.UP));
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
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        CommonMixedSlabBlockEntity.BlockStatePair modelData = LoaderUtil.instance().getMixedSlabData(level, pos);
        if (modelData == null)
            return 0;
        BlockStateModelSet models = this.getBlockStateModels();
        return models.get(modelData.top()).materialFlags(level, pos, state, random) |
            models.get(modelData.bottom()).materialFlags(level, pos, state, random);
    }

    public static class Unbaked extends CommonMixedSlabBlockStateModel.Unbaked implements CustomUnbakedBlockStateModel {
        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<? extends Unbaked> CODEC = MapCodec.unit(INSTANCE);

        private Unbaked() {
        }

        @Override
        public BlockStateModel bake(ModelBaker modelBakery) {
            return new FabricMixedSlabBlockStateModel(modelBakery);
        }

        @Override
        public MapCodec<? extends Unbaked> codec() {
            return CODEC;
        }
    }
}

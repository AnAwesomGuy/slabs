package net.anawesomguy.slabs.client.item;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import net.anawesomguy.slabs.block.MixedSlabBlockEntity;
import net.anawesomguy.slabs.registry.SlabsObjects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;

// currently not used, but should work in theory
public class MixedSlabItemModel implements ItemModel {
    protected static final Supplier<Vector3fc[]> CUBE_EXTENTS = Suppliers.memoize(() -> new Vector3fc[]{
        new Vector3f(0.0F, 0.0F, 0.0F),
        new Vector3f(1.0F, 0.0F, 0.0F),
        new Vector3f(1.0F, 1.0F, 0.0F),
        new Vector3f(1.0F, 1.0F, 1.0F),
        new Vector3f(0.0F, 1.0F, 0.0F),
        new Vector3f(0.0F, 1.0F, 1.0F),
        new Vector3f(0.0F, 0.0F, 1.0F),
        new Vector3f(1.0F, 0.0F, 0.0F),
    });

    @SuppressWarnings("deprecation")
    protected final RandomSource random = RandomSource.createThreadSafe();
    protected final ItemModel missingModel;

    protected final Matrix4fc transformation;
    // from minecraft:block/block model
    protected final ItemTransforms blockItemTransforms;

    public MixedSlabItemModel(ItemModel missingModel, Matrix4fc transformation, ItemTransforms blockItemTransforms) {
        this.missingModel = missingModel;
        this.transformation = transformation;
        this.blockItemTransforms = blockItemTransforms;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        output.appendModelIdentityElement(this);
        if (stack.hasFoil()) {
            output.setAnimated();
            output.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
        }

        MixedSlabBlockEntity.BlockStatePair data = stack.get(SlabsObjects.MIXED_SLAB_DATA);
        if (data == null) {
            // no data, use missing model
            missingModel.update(output, stack, resolver, context, level, owner, seed);
            return;
        }

        output.appendModelIdentityElement(data);
        // for some reason we can't get this from the ItemModelResolver
        ModelManager modelManager = Minecraft.getInstance().getModelManager();
        BlockStateModelSet models = modelManager.getBlockStateModelSet();
        RandomSource random = level == null ? this.random : level.getRandom();

        // Set<Vector3fc> extents = new HashSet<>();
        List<BlockStateModelPart> modelParts = new ArrayList<>(2);
        List<BakedQuad> quads = null;

        models.get(data.top()).collectParts(random, modelParts);
        models.get(data.bottom()).collectParts(random, modelParts);
        output.ensureCapacity(modelParts.size());
        for (BlockStateModelPart modelPart : modelParts) {
            // for (int vertex = 0; vertex < 4; vertex++)
            //     extents.add(quad.position(vertex));

            ItemStackRenderState.LayerRenderState layer = output.newLayer();
            if (stack.hasFoil())
                layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
            layer.setLocalTransform(this.transformation);
            layer.setItemTransform(blockItemTransforms.getTransform(context));
            layer.setExtents(CUBE_EXTENTS);
            layer.setUsesBlockLight(true);

            layer.setParticleMaterial(modelPart.particleMaterial());

            if (modelPart instanceof SimpleModelWrapper(QuadCollection quadCollection, _, _)) {
                layer.setQuads(ItemQuads.split(quadCollection.getAll()));
            } else {
                if (quads == null)
                    quads = new ArrayList<>(6);
                quads.addAll(modelPart.getQuads(null));
                quads.addAll(modelPart.getQuads(Direction.DOWN));
                quads.addAll(modelPart.getQuads(Direction.UP));
                quads.addAll(modelPart.getQuads(Direction.NORTH));
                quads.addAll(modelPart.getQuads(Direction.SOUTH));
                quads.addAll(modelPart.getQuads(Direction.EAST));
                quads.addAll(modelPart.getQuads(Direction.WEST));
                layer.setQuads(ItemQuads.split(quads));
                quads.clear();
            }
        }

        /*
        models.get(data.top()).collectParts(random, modelParts);
        for (BlockStateModelPart modelPart : modelParts) {
            quads.addAll(modelPart.getQuads(null));
            quads.addAll(modelPart.getQuads(Direction.DOWN));
            quads.addAll(modelPart.getQuads(Direction.UP));
            quads.addAll(modelPart.getQuads(Direction.NORTH));
            quads.addAll(modelPart.getQuads(Direction.SOUTH));
            quads.addAll(modelPart.getQuads(Direction.EAST));
            quads.addAll(modelPart.getQuads(Direction.WEST));
        }
        modelParts.clear();

        models.get(data.bottom()).collectParts(random, modelParts);
        for (BlockStateModelPart modelPart : modelParts) {
            quads.addAll(modelPart.getQuads(null));
            quads.addAll(modelPart.getQuads(Direction.DOWN));
            quads.addAll(modelPart.getQuads(Direction.UP));
            quads.addAll(modelPart.getQuads(Direction.NORTH));
            quads.addAll(modelPart.getQuads(Direction.SOUTH));
            quads.addAll(modelPart.getQuads(Direction.EAST));
            quads.addAll(modelPart.getQuads(Direction.WEST));
        }
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        if (stack.hasFoil())
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
        layer.setLocalTransform(this.transformation);
        layer.setExtents(CUBE_EXTENTS);
        layer.setQuads(ItemQuads.split(quads));
        */
    }

    public static final class Unbaked implements ItemModel.Unbaked {
        private static final Identifier BLOCK_BLOCK_ID = Identifier.withDefaultNamespace("block/block");

        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(INSTANCE);

        private Unbaked() {
        }

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type() {
            return CODEC;
        }

        @Override
        public ItemModel bake(BakingContext context, Matrix4fc transformation) {
            return new MixedSlabItemModel(context.missingItemModel(transformation),
                                          transformation,
                                          context.blockModelBaker().getModel(BLOCK_BLOCK_ID).getTopTransforms());
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            resolver.markDependency(BLOCK_BLOCK_ID);
        }
    }
}

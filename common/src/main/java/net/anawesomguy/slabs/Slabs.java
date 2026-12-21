package net.anawesomguy.slabs;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface Slabs {
    String MOD_ID = "slabs";
    Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    Identifier MIXED_SLAB_ID = Identifier.fromNamespaceAndPath(MOD_ID, "mixed_slab");

    static Identifier id(String path) {
        return MIXED_SLAB_ID.withPath(path);
    }

    // STATIC HELPER UTILS //

    // static <A> Codec<A> mapEncode(Codec<A> c, UnaryOperator<A> mapper) { return Codec.of(c.comap(mapper), c); }
    // static <A> Codec<A> mapDecode(Codec<A> c, UnaryOperator<A> mapper) { return Codec.of(c, c.map(mapper)); }

    /// @return `true`: looking at top half, `false`: looking at bottom half, `null`: not looking at block
    @Contract(pure = true)
    @Nullable
    static Boolean lookingAtTopHalf(Entity entity) {
        // see Entity#pick

        Vec3 start = entity.getEyePosition();
        Vec3 rotation = entity.getViewVector(0.0F);
        double reach = entity instanceof Player player ? player.blockInteractionRange() : 6.0F;
        Vec3 end = start.add(rotation.x * reach, rotation.y * reach, rotation.z * reach);
        BlockHitResult hitResult = entity.level()
                                         .clip(new ClipContext(start, end, ClipContext.Block.OUTLINE,
                                                               ClipContext.Fluid.NONE, entity));
        if (hitResult.getType() == HitResult.Type.BLOCK)
            return lookingAtTopHalf(hitResult, hitResult.getBlockPos());
        return null; // null for missed
    }

    /// `hitResult` should not be a miss, and `pos == hitResult.getBlockPos()`
    @Contract(pure = true)
    static boolean lookingAtTopHalf(BlockHitResult hitResult, BlockPos pos) {
        // assert hitResult.getType() == HitResult.Type.BLOCK && hitResult.getBlockPos() == pos;
        return hitResult.getLocation().y - pos.getY() > 0.5;
    }
}

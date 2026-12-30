package net.anawesomguy.slabs.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.ints.Int2BooleanArrayMap;
import it.unimi.dsi.fastutil.ints.Int2BooleanMap;
import net.anawesomguy.slabs.client.impl.ClientLevelAccessor;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.anawesomguy.slabs.impl.TargetedBlockDestructionProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
abstract class ClientLevelMixin extends Level implements ClientLevelAccessor {
    @Unique // this map should always have a size around like 0
    private final Int2BooleanMap slabs$destroyingSlabHalfById = new Int2BooleanArrayMap(16);

    @Shadow
    @Final
    private Minecraft minecraft;

    @SuppressWarnings("DataFlowIssue")
    private ClientLevelMixin() {
        super(null, null, null, null, false, 0);
    }

    @Shadow
    protected abstract void addBreakingParticles(BlockPos pos, Direction direction, BlockState blockState);

    @Shadow
    protected abstract void playBreakingSound(BlockPos pos, BlockState blockState);

    @ModifyExpressionValue(method = "destroyBlockProgress", at = @At(value = "NEW", target = "(ILnet/minecraft/core/BlockPos;)Lnet/minecraft/server/level/BlockDestructionProgress;"))
    private BlockDestructionProgress modifyDestructionProgressForMixedSlabs(BlockDestructionProgress original, @Local(argsOnly = true, ordinal = 0) int id) {
        if (slabs$destroyingSlabHalfById.containsKey(id))
            return new TargetedBlockDestructionProgress(original.getId(),
                                                        original.getPos(),
                                                        slabs$destroyingSlabHalfById.remove(id));
        if (this.getEntity(id) == this.minecraft.player)
            // gameMode can only be null if player is null
            // noinspection DataFlowIssue
            return new TargetedBlockDestructionProgress(original.getId(),
                                                        original.getPos(),
                                                        ((PlayerGameModeExtension)this.minecraft.gameMode).slabs$isMiningSlabTopHalf());
        return original;
    }

    @Override
    public void slabs$markMiningSlabHalf(int id, boolean topHalf) {
        slabs$destroyingSlabHalfById.put(id, topHalf);
    }

    // ACCESSORS //

    @Override
    public void slabs$addBreakingParticles(BlockPos pos, Direction direction, BlockState blockState) {
        this.addBreakingParticles(pos, direction, blockState);
    }

    @Override
    public void slabs$playBreakingSound(BlockPos pos, BlockState blockState) {
        this.playBreakingSound(pos, blockState);
    }
}

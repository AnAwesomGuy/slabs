package net.anawesomguy.slabs.client;

import net.anawesomguy.slabs.SidedUtil;
import net.anawesomguy.slabs.client.impl.ClientLevelAccessor;
import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class SidedUtilClient extends SidedUtil {
    @Override
    @Nullable
    public PlayerGameModeExtension getGameModeExtension(Player player) {
        return player == Minecraft.getInstance().player ?
            ((PlayerGameModeExtension)Minecraft.getInstance().gameMode) :
            (player instanceof ServerPlayer serverPlayer ?
                ((PlayerGameModeExtension)serverPlayer.gameMode) :
                null);
    }

    // STATIC STUFF //

    public static void addBreakingBlockEffects(ClientLevel level, BlockState state, BlockPos pos, Direction direction, boolean playSound) {
        if (state.isAir())
            return;

        if (playSound)
            ((ClientLevelAccessor)level).slabs$playBreakingSound(pos, state);

        ((ClientLevelAccessor)level).slabs$addBreakingParticles(pos, direction, state);
    }
}

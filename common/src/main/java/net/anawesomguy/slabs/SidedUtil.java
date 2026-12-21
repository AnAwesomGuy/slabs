package net.anawesomguy.slabs;

import net.anawesomguy.slabs.impl.PlayerGameModeExtension;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

public class SidedUtil {
    private static SidedUtil instance;

    @Contract(pure = true)
    public static SidedUtil instance() {
        return SidedUtil.instance == null ? SidedUtil.instance = new SidedUtil() : SidedUtil.instance;
    }

    @ApiStatus.Internal
    public static void setInstance(SidedUtil instance) {
        SidedUtil.instance = instance;
    }

    // ABSTRACT METHODS //

    @Contract(pure = true)
    @Nullable
    public PlayerGameModeExtension getGameModeExtension(Player player) {
        return player instanceof ServerPlayer serverPlayer ? ((PlayerGameModeExtension)serverPlayer.gameMode) : null;
    }
}

package net.anawesomguy.slabs.impl;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.jetbrains.annotations.Contract;

/// Mixin interface-injected on [MultiPlayerGameMode] and [ServerPlayerGameMode]
public interface PlayerGameModeExtension {
    /// Sets the current half of the mixed slab the player is mining.
    ///
    /// DOES **NOT** sync the change, do that yourself.
    ///
    /// @param topHalf if the player is mining the top half of a mixed slab
    void slabs$setMiningSlabTopHalf(boolean topHalf);

    /// @return whether the player is mining the top half of a mixed slab
    @Contract(pure = true)
    boolean slabs$isMiningSlabTopHalf();
}

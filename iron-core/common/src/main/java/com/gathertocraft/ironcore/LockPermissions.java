package com.gathertocraft.ironcore;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Operator bypass shared by every lock check. */
public final class LockPermissions {
  private LockPermissions() {}

  /** OP level 2+ bypasses locks entirely (open, break, upgrade, configure). */
  public static boolean isOperator(Player player) {
    return player instanceof ServerPlayer serverPlayer && serverPlayer.hasPermissions(2);
  }
}

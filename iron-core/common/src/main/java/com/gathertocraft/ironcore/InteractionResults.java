package com.gathertocraft.ironcore;

import net.minecraft.world.InteractionResult;

/** Version bridge for server-side item-use results. */
public final class InteractionResults {
  private InteractionResults() {}

  /** Success from server-side {@code use}/{@code useOn} paths (the client returns early). */
  public static InteractionResult serverSuccess() {
    /*? if >=1.21.2 { */
    return InteractionResult.SUCCESS_SERVER;
    /*?} else { */
    // return InteractionResult.SUCCESS;
    /*?} */
  }
}

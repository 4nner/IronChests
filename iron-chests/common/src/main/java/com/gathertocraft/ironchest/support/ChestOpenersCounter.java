package com.gathertocraft.ironchest.support;

import com.gathertocraft.ironchest.screenhandlers.ChestScreenHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Opener counter installed on IronChests chests.
 *
 * <p>Replicates vanilla's anonymous counter exactly (open/close sounds, open-count block events,
 * vanilla-menu matching) and additionally counts our screens, so lids animate and the upgrade gate
 * sees viewers. A counter subclass is used instead of reading vanilla's because the anonymous
 * counter's outer reference keeps its intermediary name ({@code field_27211}) in remapped
 * environments, where neither accessors nor shadows can locate {@code this$0}.
 */
public class ChestOpenersCounter extends ContainerOpenersCounter {
  private final ChestBlockEntity chest;

  public ChestOpenersCounter(ChestBlockEntity chest) {
    this.chest = chest;
  }

  @Override
  protected void onOpen(Level level, BlockPos pos, BlockState state) {
    playSound(level, pos, SoundEvents.CHEST_OPEN);
  }

  @Override
  protected void onClose(Level level, BlockPos pos, BlockState state) {
    playSound(level, pos, SoundEvents.CHEST_CLOSE);
  }

  @Override
  protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int i, int j) {
    level.blockEvent(pos, state.getBlock(), 1, j);
  }

  @Override
  protected boolean isOwnContainer(Player player) {
    if (player.containerMenu instanceof ChestMenu chestMenu) {
      Container container = chestMenu.getContainer();
      if (container == this.chest
          || (container instanceof CompoundContainer compound
              && compound.contains(this.chest))) {
        return true;
      }
    }
    if (player.containerMenu instanceof ChestScreenHandler handler) {
      if (handler.getBlockInventory() == this.chest) {
        return true;
      }
      BlockPos menuPos = handler.getChestBlockPos();
      if (menuPos != null && menuPos.equals(this.chest.getBlockPos())) {
        return true;
      }
    }
    return false;
  }

  /**
   * Vanilla's positional open/close sound, single-chest path. IronChests chests never double, so
   * the seam handling vanilla needs for double chests is unreachable here.
   */
  private static void playSound(Level level, BlockPos pos, SoundEvent sound) {
    level.playSound(
        null,
        pos.getX() + 0.5,
        pos.getY() + 0.5,
        pos.getZ() + 0.5,
        sound,
        SoundSource.BLOCKS,
        0.5F,
        level.random.nextFloat() * 0.1F + 0.9F);
  }
}

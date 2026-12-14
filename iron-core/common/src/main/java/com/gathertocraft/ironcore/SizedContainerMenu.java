package com.gathertocraft.ironcore;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.jspecify.annotations.Nullable;

public class SizedContainerMenu extends AbstractContainerMenu {
  private final Container container;
  private final TierSpec tier;
  private final int playerRows;
  private final @Nullable BlockPos chestBlockPos;

  public SizedContainerMenu(
      MenuType<?> menuType,
      TierSpec tier,
      int syncId,
      Inventory playerInventory,
      Container container) {
    super(menuType, syncId);
    checkContainerSize(container, tier.size());
    this.tier = tier;
    this.playerRows = ExtendedInventory.playerRows(playerInventory);
    this.container = container;
    this.chestBlockPos =
        container instanceof ChestBlockEntity blockEntity ? blockEntity.getBlockPos() : null;
    container.startOpen(playerInventory.player);

    int columns = tier.rowLength();
    int rows = tier.rowCount();
    int slotIndex = 0;
    int containerSlotX = ContainerGuiLayout.containerSlotStartX(columns);

    for (int row = 0; row < rows; row++) {
      int slotY = ContainerGuiLayout.SLOT_SIZE + row * ContainerGuiLayout.SLOT_SIZE;
      for (int column = 0; column < columns; column++) {
        this.addSlot(
            new ConstrainedSlot(
                container,
                slotIndex++,
                containerSlotX + column * ContainerGuiLayout.SLOT_SIZE,
                slotY));
      }
    }

    int playerInventoryX = ContainerGuiLayout.playerInventoryX(columns);
    int playerInventoryY = ContainerGuiLayout.playerInventoryY(rows);
    int hotbarOffset = ContainerGuiLayout.hotbarOffset(this.playerRows);
    for (int row = 0; row < this.playerRows; row++) {
      for (int column = 0; column < 9; column++) {
        this.addSlot(
            /*? if >=26.4 { */
            new Slot(
                playerInventory,
                column + row * 9 + 9,
                playerInventoryX + column * ContainerGuiLayout.SLOT_SIZE,
                playerInventoryY + row * ContainerGuiLayout.SLOT_SIZE,
                Slot.Section.INVENTORY));
        /*?} */
        /*? if <26.4 { */
        /*new Slot(
            playerInventory,
            column + row * 9 + 9,
            playerInventoryX + column * ContainerGuiLayout.SLOT_SIZE,
            playerInventoryY + row * ContainerGuiLayout.SLOT_SIZE));
        */
        /*?} */
      }
    }
    for (int column = 0; column < 9; column++) {
      this.addSlot(
          /*? if >=26.4 { */
          new Slot(
              playerInventory,
              column,
              playerInventoryX + column * ContainerGuiLayout.SLOT_SIZE,
              playerInventoryY + hotbarOffset,
              Slot.Section.HOTBAR));
      /*?} */
      /*? if <26.4 { */
      /*new Slot(
          playerInventory,
          column,
          playerInventoryX + column * ContainerGuiLayout.SLOT_SIZE,
          playerInventoryY + hotbarOffset));
      */
      /*?} */
    }
  }

  public int getPlayerRows() {
    return this.playerRows;
  }

  public boolean isExtendedInventory() {
    return this.playerRows > ExtendedInventory.VANILLA_PLAYER_ROWS;
  }

  public int getChestRows() {
    return tier.rowCount();
  }

  public int getChestColumns() {
    return tier.rowLength();
  }

  public Container getBlockInventory() {
    return container;
  }

  public @Nullable BlockPos getChestBlockPos() {
    return chestBlockPos;
  }

  @Override
  public ItemStack quickMoveStack(Player player, int slotIndex) {
    ItemStack movedStack = ItemStack.EMPTY;
    Slot slot = this.slots.get(slotIndex);
    if (slot != null && slot.hasItem()) {
      ItemStack stackInSlot = slot.getItem();
      movedStack = stackInSlot.copy();
      int containerSlots = tier.size();
      if (slotIndex < containerSlots) {
        if (!this.moveItemStackTo(stackInSlot, containerSlots, this.slots.size(), true)) {
          return ItemStack.EMPTY;
        }
      } else if (!this.moveItemStackTo(stackInSlot, 0, containerSlots, false)) {
        return ItemStack.EMPTY;
      }

      if (stackInSlot.isEmpty()) {
        slot.setByPlayer(ItemStack.EMPTY);
      } else {
        slot.setChanged();
      }
    }
    return movedStack;
  }

  @Override
  public boolean stillValid(Player player) {
    return container.stillValid(player);
  }

  @Override
  public void removed(Player player) {
    super.removed(player);
    container.stopOpen(player);
  }

  public static Container createClientContainer(TierSpec tier) {
    return new SimpleContainer(tier.size());
  }

  /**
   * Chest Slot filtering {@link Container#canPlaceItem}: filters what items can be placed in a slot
   * by clicking or shift-clicking. Hoppers are handled by {@code canPlaceItem}.
   */
  private static final class ConstrainedSlot extends Slot {
    private final Container container;
    private final int slotIndex;

    ConstrainedSlot(Container container, int slotIndex, int x, int y) {
      /*? if >=26.4 { */
      super(container, slotIndex, x, y, Slot.Section.CONTAINER);
      /*?} */
      /*? if <26.4 { */
      /*super(container, slotIndex, x, y);
       */
      /*?} */
      this.container = container;
      this.slotIndex = slotIndex;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
      return this.container.canPlaceItem(this.slotIndex, stack);
    }
  }
}

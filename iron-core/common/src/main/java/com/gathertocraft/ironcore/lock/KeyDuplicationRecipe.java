package com.gathertocraft.ironcore.lock;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * One keyed key plus one blank key yields two copies of the keyed key. Two keyed keys never match,
 * so different ids cannot merge by accident.
 */
public class KeyDuplicationRecipe extends CustomRecipe {
  /*? if >=1.21.2 { */
  public static final net.minecraft.world.item.crafting.CustomRecipe.Serializer<
          KeyDuplicationRecipe>
      SERIALIZER =
          new net.minecraft.world.item.crafting.CustomRecipe.Serializer<>(
              KeyDuplicationRecipe::new);

  /*?} else { */
  // public static final
  // net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<KeyDuplicationRecipe>
  //     SERIALIZER =
  //         new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(
  //             KeyDuplicationRecipe::new);
  /*?} */

  public KeyDuplicationRecipe(CraftingBookCategory category) {
    super(category);
  }

  @Override
  public boolean matches(CraftingInput input, Level level) {
    return keyed(input) != null;
  }

  @Override
  public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
    ItemStack keyed = keyed(input);
    if (keyed == null) {
      return ItemStack.EMPTY;
    }
    return keyed.copyWithCount(2);
  }

  private static ItemStack keyed(CraftingInput input) {
    ItemStack keyed = null;
    boolean blank = false;
    for (ItemStack stack : input.items()) {
      if (stack.isEmpty()) {
        continue;
      }
      if (!(stack.getItem() instanceof KeyItem) || stack.getCount() != 1) {
        return null;
      }
      if (KeyItem.readKeyId(stack) != null) {
        if (keyed != null) {
          return null;
        }
        keyed = stack;
      } else {
        if (blank) {
          return null;
        }
        blank = true;
      }
    }
    return blank ? keyed : null;
  }

  /*? if <1.21.2 { */
  // @Override
  // public boolean canCraftInDimensions(int width, int height) {
  //   return width * height >= 2;
  // }
  /*?} */

  /*? if >=1.21.2 { */
  @Override
  public net.minecraft.world.item.crafting.PlacementInfo placementInfo() {
    return net.minecraft.world.item.crafting.PlacementInfo.NOT_PLACEABLE;
  }

  @Override
  public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() {
    return net.minecraft.world.item.crafting.RecipeBookCategories.CRAFTING_MISC;
  }

  /*?} */

  @Override
  public RecipeSerializer<KeyDuplicationRecipe> getSerializer() {
    return SERIALIZER;
  }
}

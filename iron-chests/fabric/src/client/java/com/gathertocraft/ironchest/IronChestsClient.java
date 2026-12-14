package com.gathertocraft.ironchest;

import com.gathertocraft.ironchest.blocks.ChestTypes;
import com.gathertocraft.ironchest.blocks.blockentities.GenericChestEntity;
import com.gathertocraft.ironchest.client.ChestEntityRenderer;
import com.gathertocraft.ironchest.client.ChestScreen;
import com.gathertocraft.ironchest.screenhandlers.ChestScreenHandler;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

public class IronChestsClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    /*? if >=26.4 { */
    @SuppressWarnings("unchecked")
    var screens =
        (net.minecraft.core.WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>)
            net.minecraft.client.core.registries.BuiltInClientRegistries.MENU_SCREEN;
    /*?} */
    for (ChestTypes type : ChestTypes.PLAYABLE) {
      /*? if >=26.4 { */
      MenuScreens.register(screens, type.getMenuType(), chestScreen());
      /*?} */
      /*? if <26.4 { */
      /*MenuScreens.register(type.getMenuType(), chestScreen());
       */
      /*?} */
    }
    for (ChestTypes type : ChestTypes.PLAYABLE) {
      registerRenderer(type.getBlockEntityType());
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void registerRenderer(
      BlockEntityType<? extends ChestBlockEntity> blockEntityType) {
    /*? if >=26.4 { */
    BlockEntityRenderers.register(
        (net.minecraft.core.WritableRegistry)
            net.minecraft.client.core.registries.BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
        (BlockEntityType<GenericChestEntity>) blockEntityType,
        chestRenderer());
    /*?} */
    /*? if <26.4 { */
    /*BlockEntityRenderers.register(
       (BlockEntityType<GenericChestEntity>) blockEntityType, chestRenderer());
    */
    /*?} */
  }

  private static MenuScreens.ScreenConstructor<ChestScreenHandler, ChestScreen> chestScreen() {
    return new MenuScreens.ScreenConstructor<>() {
      @Override
      public ChestScreen create(ChestScreenHandler menu, Inventory inventory, Component title) {
        return new ChestScreen(menu, inventory, title);
      }
    };
  }

  private static BlockEntityRendererProvider<GenericChestEntity, ChestRenderState> chestRenderer() {
    return new BlockEntityRendererProvider<>() {
      @Override
      public BlockEntityRenderer<GenericChestEntity, ChestRenderState> create(
          BlockEntityRendererProvider.Context context) {
        return new ChestEntityRenderer<>(context);
      }
    };
  }
}

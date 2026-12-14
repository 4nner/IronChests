package com.gathertocraft.ironchest;

import com.gathertocraft.ironchest.blocks.ChestTypes;
import com.gathertocraft.ironchest.blocks.blockentities.GenericChestEntity;
import com.gathertocraft.ironchest.client.ChestEntityRenderer;
import com.gathertocraft.ironchest.client.ChestScreen;
import com.gathertocraft.ironchest.screenhandlers.ChestScreenHandler;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

/*? if <26.4 { */
/*import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*/
/*?} */

@Mod(value = IronChestsCommon.MOD_ID, dist = Dist.CLIENT)
public class IronChestsNeoForgeClient {
  public IronChestsNeoForgeClient(IEventBus modBus) {
    /*? if >=26.4 { */
    DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> menuScreens =
        DeferredRegister.create(
            net.minecraft.client.core.registries.ClientRegistries.MENU_SCREEN,
            IronChestsCommon.MOD_ID);
    DeferredRegister<BlockEntityRendererProvider<?, ?>> renderers =
        DeferredRegister.create(
            net.minecraft.client.core.registries.ClientRegistries.BLOCK_ENTITY_RENDERER,
            IronChestsCommon.MOD_ID);
    for (ChestTypes type : ChestTypes.PLAYABLE) {
      menuScreens.register(type.registryId, IronChestsNeoForgeClient::chestScreen);
      renderers.register(type.registryId, IronChestsNeoForgeClient::chestRenderer);
    }
    menuScreens.register(modBus);
    renderers.register(modBus);
    /*?} */
    /*? if <26.4 { */
    /*modBus.addListener(
        (RegisterMenuScreensEvent event) -> {
          for (ChestTypes type : ChestTypes.PLAYABLE) {
            event.register(type.getMenuType(), chestScreen());
          }
        });
    modBus.addListener(
        (EntityRenderersEvent.RegisterRenderers event) -> {
          for (ChestTypes type : ChestTypes.PLAYABLE) {
            event.registerBlockEntityRenderer(
                (net.minecraft.world.level.block.entity.BlockEntityType<GenericChestEntity>)
                    type.getBlockEntityType(),
                chestRenderer());
          }
        });
    */
    /*?} */
  }

  // Fresh instances per registry entry: registries reject duplicate values, and
  // stateless lambdas are shared singletons per call site.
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

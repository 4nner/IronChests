package com.gathertocraft.ironchest.registry;

import com.gathertocraft.ironchest.IronChestsCommon;
import com.gathertocraft.ironchest.blocks.ChestTypes;
import com.gathertocraft.ironchest.blocks.GenericChestBlock;
import com.gathertocraft.ironcore.platform.Platforms;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {
  private ModBlocks() {}

  public static void registerBlocks() {
    for (ChestTypes type : ChestTypes.PLAYABLE) {
      type.bindBlock(
          Platforms.registry()
              .register(
                  BuiltInRegistries.BLOCK,
                  ResourceLocation.fromNamespaceAndPath(IronChestsCommon.MOD_ID, type.registryId),
                  () -> create(type)));
    }
  }

  private static Block create(ChestTypes type) {
    return ModUpgradeBindings.bindChest(type, new GenericChestBlock(blockProperties(type), type));
  }

  private static BlockBehaviour.Properties blockProperties(ChestTypes type) {
    BlockBehaviour.Properties properties = type.blockProperties();
    /*? if >=1.21.2 { */
    properties =
        properties.setId(
            ResourceKey.create(
                Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(IronChestsCommon.MOD_ID, type.registryId)));
    /*?} */
    return properties;
  }
}

package com.gathertocraft.ironchest.client;

import com.gathertocraft.ironchest.blocks.GenericChestBlock;
import com.gathertocraft.ironchest.blocks.blockentities.CrystalChestEntity;
import com.gathertocraft.ironchest.blocks.blockentities.GenericChestEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ChestModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;

/**
 * Single-chest renderer with per-tier textures, plus the crystal chest's floating item display.
 *
 * <p>Iron chests never form doubles (placement and neighbor updates force {@code SINGLE}), so the
 * vanilla double-chest path is skipped: lid openness comes straight from {@link
 * LidBlockEntity#getOpenNess(float)} with vanilla's easing curve.
 */
public class ChestEntityRenderer<T extends BlockEntity & LidBlockEntity> extends ChestRenderer<T> {
  private final ChestModel singleModel;

  public ChestEntityRenderer(BlockEntityRendererProvider.Context context) {
    super(context);
    this.singleModel = new ChestModel(context.bakeLayer(ModelLayers.CHEST));
  }

  @Override
  public void render(
      T blockEntity,
      float partialTick,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      int packedOverlay) {
    Material material = null;
    if (blockEntity instanceof GenericChestEntity
        && blockEntity.getBlockState().getBlock() instanceof GenericChestBlock chestBlock) {
      material = new Material(Sheets.CHEST_SHEET, chestBlock.getType().texture);
    }
    if (material == null) {
      super.render(blockEntity, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    } else {
      float facing = blockEntity.getBlockState().getValue(ChestBlock.FACING).toYRot();
      poseStack.pushPose();
      poseStack.translate(0.5F, 0.5F, 0.5F);
      poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
      poseStack.translate(-0.5F, -0.5F, -0.5F);
      float openness = blockEntity.getOpenNess(partialTick);
      openness = 1.0F - openness;
      openness = 1.0F - openness * openness * openness;
      VertexConsumer vertexConsumer = material.buffer(bufferSource, RenderType::entityCutout);
      this.singleModel.setupAnim(openness);
      this.singleModel.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay);
      poseStack.popPose();
    }
    if (blockEntity instanceof CrystalChestEntity crystal) {
      renderItems(
          blockEntity,
          crystal.getTopStacks(),
          partialTick,
          poseStack,
          bufferSource,
          packedLight,
          packedOverlay);
    }
  }

  private void renderItems(
      T blockEntity,
      NonNullList<ItemStack> items,
      float partialTick,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      int packedOverlay) {
    Minecraft mc = Minecraft.getInstance();
    Level level = mc.level;
    if (level == null) {
      return;
    }
    float rotation = level.getGameTime() + partialTick;
    int seed = (int) blockEntity.getBlockPos().asLong();
    int i = 0;
    for (int j = 0; j < 3; j++) {
      renderItem(
          0.55,
          0.3 + j * 0.5,
          0.7,
          items.get(i++),
          poseStack,
          bufferSource,
          packedLight,
          packedOverlay,
          seed,
          mc,
          level,
          rotation);
    }
    for (int j = 0; j < 3; j++) {
      renderItem(
          1.4,
          0.3 + j * 0.5,
          0.7,
          items.get(i++),
          poseStack,
          bufferSource,
          packedLight,
          packedOverlay,
          seed,
          mc,
          level,
          rotation);
    }
    for (int j = 0; j < 3; j++) {
      renderItem(
          0.55,
          0.3 + j * 0.5,
          1.4,
          items.get(i++),
          poseStack,
          bufferSource,
          packedLight,
          packedOverlay,
          seed,
          mc,
          level,
          rotation);
    }
    for (int j = 0; j < 3; j++) {
      renderItem(
          1.4,
          0.3 + j * 0.5,
          1.4,
          items.get(i++),
          poseStack,
          bufferSource,
          packedLight,
          packedOverlay,
          seed,
          mc,
          level,
          rotation);
    }
  }

  private void renderItem(
      double x,
      double y,
      double z,
      ItemStack item,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      int packedOverlay,
      int seed,
      Minecraft mc,
      Level level,
      float rotation) {
    if (item.isEmpty()) {
      return;
    }
    poseStack.pushPose();
    poseStack.scale(0.5F, 0.5F, 0.5F);
    poseStack.translate((float) x, (float) y, (float) z);
    poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
    mc.getItemRenderer()
        .renderStatic(
            item,
            ItemDisplayContext.GROUND,
            packedLight,
            packedOverlay,
            poseStack,
            bufferSource,
            level,
            seed);
    poseStack.popPose();
  }
}

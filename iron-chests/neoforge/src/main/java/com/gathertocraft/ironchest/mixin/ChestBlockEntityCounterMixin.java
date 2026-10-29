package com.gathertocraft.ironchest.mixin;

import com.gathertocraft.ironchest.blocks.blockentities.GenericChestEntity;
import com.gathertocraft.ironchest.support.ChestOpenersCounter;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Installs {@link ChestOpenersCounter} on IronChests chests only. Vanilla chests keep vanilla's
 * counter, so their behavior (including double-chest sound centering) stays untouched. See that
 * class for why the vanilla anonymous counter is replaced rather than read.
 */
@Mixin(ChestBlockEntity.class)
public abstract class ChestBlockEntityCounterMixin {
  @Shadow @Final @Mutable
  private ContainerOpenersCounter openersCounter;

  @Inject(method = "<init>", at = @At("TAIL"))
  private void ironchest$installCounter(CallbackInfo ci) {
    if ((Object) this instanceof GenericChestEntity) {
      this.openersCounter = new ChestOpenersCounter((ChestBlockEntity) (Object) this);
    }
  }
}

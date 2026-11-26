package com.alpoyy.visible.mixin.hat;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import com.alpoyy.visible.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Hides the carved pumpkin camera overlay while the hat piece is hidden.
 * Minecraft 1.21.11 renders these overlays in Gui#renderCameraOverlays via
 * Gui#renderTextureOverlay; the pumpkin variant is identified by its texture.
 */
@Mixin(Gui.class)
public class HudMixin {
  @WrapWithCondition(
    method = "renderCameraOverlays",
    at = @At(
      value = "INVOKE",
      target = "Lnet/minecraft/client/gui/Gui;renderTextureOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/Identifier;F)V"
    )
  )
  private boolean visible_id$hidePumpkinOverlay(Gui instance, GuiGraphics graphics, Identifier texture, float alpha) {
    LocalPlayer player = Minecraft.getInstance().player;
    if (player == null) {
      return true;
    }

    // Only interfere with the pumpkin blur overlay
    if (!texture.equals(Identifier.withDefaultNamespace("textures/misc/pumpkinblur.png"))) {
      return true;
    }

    if (!player.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN)) {
      return true;
    }

    var config = ModConfig.INSTANCE.getApplicable(player.getUUID());
    return config.hat.base();
  }
}

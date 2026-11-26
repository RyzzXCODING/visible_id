package com.alpoyy.visible.mixin.hat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import com.alpoyy.visible.VisibleClient;
import com.alpoyy.visible.mixin.ItemStackRenderStateAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CustomHeadLayer.class)
public class CustomHeadLayerMixin {
  @Inject(
    method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/EntityRenderState;FF)V",
    at = @At("HEAD"),
    cancellable = true
  )
  private void hideHat(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int j, EntityRenderState entityRenderState, float f, float g, CallbackInfo ci) {
    if (!(entityRenderState instanceof LivingEntityRenderState livingEntityRenderState)) {
      return;
    }

    var config = livingEntityRenderState.getData(VisibleClient.ARMOR_CONFIG_KEY);
    if (config == null) {
      return;
    }

    if (!config.hat.base()) {
      ci.cancel();
    }

    if (!config.hat.glint() && !livingEntityRenderState.headItem.isEmpty()) {
      var accessible = (ItemStackRenderStateAccessor) livingEntityRenderState.headItem;

      for (int i = 0; i < accessible.getActiveLayerCount(); i++) {
        accessible.getLayers()[i].setFoilType(ItemStackRenderState.FoilType.NONE);
      }
    }
  }
}

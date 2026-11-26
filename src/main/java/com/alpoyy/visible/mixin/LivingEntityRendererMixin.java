package com.alpoyy.visible.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import com.alpoyy.visible.VisibleClient;
import com.alpoyy.visible.config.ModConfig;
import com.alpoyy.visible.pond.ArmorConfigContraband;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity> {

    @Inject(
            method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void visible_id$removeLabel(T livingEntity, double d, CallbackInfoReturnable<Boolean> cir) {
        if (
                !ModConfig.INSTANCE.getApplicable(livingEntity.getUUID()).showNameTag
        ) cir.setReturnValue(false);
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void visible_id$updateRenderState(LivingEntity livingEntity, LivingEntityRenderState livingEntityRenderState, float f, CallbackInfo ci) {
        if (livingEntityRenderState instanceof AvatarRenderState renderState) {
            var armorConfig = ModConfig.INSTANCE.getApplicable(livingEntity.getUUID());

            if (livingEntity instanceof ArmorConfigContraband contraband && contraband.visible_id$getArmorConfig() != null) {
                armorConfig = contraband.visible_id$getArmorConfig();
            }

            renderState.setData(VisibleClient.ARMOR_CONFIG_KEY, armorConfig);
        }
    }
}

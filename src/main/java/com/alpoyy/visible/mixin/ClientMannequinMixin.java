package com.alpoyy.visible.mixin;

import net.minecraft.client.entity.ClientMannequin;
import com.alpoyy.visible.config.ArmorConfig;
import com.alpoyy.visible.pond.ArmorConfigContraband;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ClientMannequin.class)
public class ClientMannequinMixin implements ArmorConfigContraband {
  @Unique
  private ArmorConfig armorConfig;

  @Override
  public void visible_id$setArmorConfig(ArmorConfig armorConfig) {
    this.armorConfig = armorConfig;
  }

  @Override
  public @Nullable ArmorConfig visible_id$getArmorConfig() {
    return armorConfig;
  }
}

package com.alpoyy.visible;

import com.alpoyy.visible.config.ArmorConfig;
import com.alpoyy.visible.util.ArmorConfigComponent;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;

public class Components implements EntityComponentInitializer {
  public static final ComponentKey<ArmorConfigComponent> ARMOR_CONFIG =
    ComponentRegistry.getOrCreate(Visible.id("armor_config"), ArmorConfigComponent.class);

  @Override
  public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
    registry.registerForPlayers(
      ARMOR_CONFIG,
      player -> new ArmorConfigComponent(ArmorConfig.VANILLA_VALUES),
      RespawnCopyStrategy.ALWAYS_COPY
    );
  }
}

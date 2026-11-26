package com.alpoyy.visible;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import com.alpoyy.visible.client.Keybinds;
import com.alpoyy.visible.config.ArmorConfig;
import com.alpoyy.visible.config.ModConfig;
import com.alpoyy.visible.config.SyncedModConfig;
import com.alpoyy.visible.net.SettingsUpdatePacket;

public class VisibleClient implements ClientModInitializer {
  public static final RenderStateDataKey<ArmorConfig> ARMOR_CONFIG_KEY = RenderStateDataKey.create();

  public static SyncedModConfig serverConfig = null;

  @Override
  public void onInitializeClient() {
    ModConfig.INSTANCE.ensureValid();

    Keybinds.register();
    ClientTickEvents.END_CLIENT_TICK.register(this::tick);

    initNetworking();
  }

  private void initNetworking() {
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
      serverConfig = null;
    });
  }

  public static void syncToServer(ArmorConfig config) {
    if (!Visible.NET_CHANNEL.canSendToServer()) {
      return;
    }

    var player = Minecraft.getInstance().player;
    if (player != null) {
      var component = player.getComponent(Components.ARMOR_CONFIG);
      component.setConfig(config);

      Visible.NET_CHANNEL.clientHandle().send(new SettingsUpdatePacket(config));
    }
  }

  public void tick(Minecraft client) {
    Keybinds.tick(client);
  }
}

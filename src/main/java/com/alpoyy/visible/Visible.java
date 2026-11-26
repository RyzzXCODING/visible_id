package com.alpoyy.visible;

import io.wispforest.owo.network.OwoNetChannel;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import com.alpoyy.visible.config.ModConfigServer;
import com.alpoyy.visible.net.ConfigSyncPacket;
import com.alpoyy.visible.net.SettingsUpdatePacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Visible implements ModInitializer {
  public static final String MODID = "visible_id";
  public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

  public static final OwoNetChannel NET_CHANNEL = OwoNetChannel.createOptional(id("networking"));

  @Override
  public void onInitialize() {
    ModConfigServer.load();

    initNetworking();
  }

  private static void initNetworking() {
    NET_CHANNEL.registerClientbound(ConfigSyncPacket.class, ConfigSyncPacket::handleClient);
    NET_CHANNEL.registerServerbound(SettingsUpdatePacket.class, SettingsUpdatePacket::handleServer);

    ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
      if (NET_CHANNEL.canSendToPlayer(handler)) {
        NET_CHANNEL.serverHandle(handler.player).send(new ConfigSyncPacket(ModConfigServer.INSTANCE.synced));
      }

      handler.getPlayer().getComponent(Components.ARMOR_CONFIG).ensureValid();
    });
  }

  public static Identifier id(String path) {
    return Identifier.fromNamespaceAndPath(MODID, path);
  }
}

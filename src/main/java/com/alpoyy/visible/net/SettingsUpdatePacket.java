package com.alpoyy.visible.net;

import io.wispforest.owo.network.ServerAccess;
import com.alpoyy.visible.Components;
import com.alpoyy.visible.config.ArmorConfig;

public record SettingsUpdatePacket(ArmorConfig settings) {
  public void handleServer(ServerAccess access) {
    var component = Components.ARMOR_CONFIG.get(access.player());
    component.setConfig(settings());
    component.ensureValid();
    Components.ARMOR_CONFIG.sync(access.player());
  }
}

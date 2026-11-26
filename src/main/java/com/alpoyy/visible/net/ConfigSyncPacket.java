package com.alpoyy.visible.net;

import io.wispforest.owo.network.ClientAccess;
import com.alpoyy.visible.VisibleClient;
import com.alpoyy.visible.config.SyncedModConfig;

public record ConfigSyncPacket(SyncedModConfig config) {
  public void handleClient(ClientAccess access) {
    VisibleClient.serverConfig = config;
  }
}

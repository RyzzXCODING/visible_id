package com.alpoyy.visible.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import com.alpoyy.visible.config.ModConfig;
import com.alpoyy.visible.gui.VisibleScreen;
import org.lwjgl.glfw.GLFW;

public class Keybinds {
  public static KeyMapping OPEN_GUI;
  public static KeyMapping GLOBAL_TOGGLE;

  private static final KeyMapping.Category KEYBIND_CATEGORY = new KeyMapping.Category(com.alpoyy.visible.Visible.id("visible"));

  public static void register() {
    OPEN_GUI = KeyBindingHelper.registerKeyBinding(new KeyMapping(
      "key.visible_id.open_gui",
      InputConstants.Type.KEYSYM,
      GLFW.GLFW_KEY_V,
      KEYBIND_CATEGORY
    ));

    GLOBAL_TOGGLE = KeyBindingHelper.registerKeyBinding(new KeyMapping(
      "key.visible_id.global_toggle",
      InputConstants.Type.KEYSYM,
      GLFW.GLFW_KEY_J,
      KEYBIND_CATEGORY
    ));
  }

  public static void tick(Minecraft client) {
    while (OPEN_GUI.consumeClick()) {
      // Never open a second instance of the GUI on top of itself
      if (client.screen == null || !(client.screen instanceof VisibleScreen)) {
        client.setScreen(VisibleScreen.createConfigScreen(client.screen));
      }
    }
    while (GLOBAL_TOGGLE.consumeClick()) {
      ModConfig.INSTANCE.update(() -> ModConfig.INSTANCE.globalEnabled = !ModConfig.INSTANCE.globalEnabled);
      if (client.player != null) {
        client.player.displayClientMessage(
          Component.translatable(
            "key.visible_id." +
              (ModConfig.INSTANCE.globalEnabled ? "global_toggle.enable" : "global_toggle.disable")
          ),
          true
        );
      }
    }
  }
}

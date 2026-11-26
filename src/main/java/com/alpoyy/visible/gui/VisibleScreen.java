package com.alpoyy.visible.gui;

import io.wispforest.owo.braid.core.BraidScreen;
import io.wispforest.owo.braid.framework.widget.Widget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import com.alpoyy.visible.Components;
import com.alpoyy.visible.Visible;
import com.alpoyy.visible.config.ArmorConfig;
import com.alpoyy.visible.config.ModConfig;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Visible main screen. Background: the vanilla blur post-effect is
 * applied to the world behind the interface (via the screen's blurred
 * background path), with a subtle dark tint on top for readability. The
 * frosted glass panels stay translucent so the scene remains visible.
 */
public class VisibleScreen extends BraidScreen {
  private final Screen parent;

  public VisibleScreen(Widget widget, Screen parent) {
    super(widget);
    this.parent = parent;
  }

  @Override
  public void onClose() {
    this.minecraft.setScreen(this.parent);
  }

  @Override
  public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    if (this.minecraft != null && this.minecraft.level != null) {
      // In-world: blur the live scene behind the GUI (vanilla post-effect),
      // then add a gentle dark gradient so text stays readable over any biome.
      this.renderBlurredBackground(graphics);
      renderTint(graphics);
    } else {
      // In menus there is no scene to blur; use the vanilla dark backdrop.
      super.renderBackground(graphics, mouseX, mouseY, partialTick);
    }
  }

  private void renderTint(GuiGraphics graphics) {
    int w = this.width;
    int h = this.height;
    graphics.fillGradient(0, 0, w, h, 0x501A2634, 0x6E0B1118);
  }

  // ── Construction ────────────────────────────────────────────────────────────

  public static VisibleScreen createConfigScreen(@Nullable Screen parent) {
    var player = Minecraft.getInstance().player;
    if (Visible.NET_CHANNEL.canSendToServer() && player != null) {
      var component = player.getComponent(Components.ARMOR_CONFIG);
      return new VisibleScreen(
        new ScreenRoot(
          true,
          new PlayerOption(component.getConfig(), player.getUUID(), player, Component.translatable("gui.visible_id.armor.synced")),
          null,
          List.of()
        ),
        parent
      );
    } else {
      return createLocalConfigScreen(parent);
    }
  }

  public static VisibleScreen createLocalConfigScreen(@Nullable Screen parent) {
    var player = Minecraft.getInstance().player;
    var globalOption = new PlayerOption(
      ModConfig.INSTANCE.global,
      Minecraft.getInstance().getGameProfile().id(),
      player,
      Component.translatable("gui.visible_id.armor.global")
    );

    var storedOptions = ModConfig.INSTANCE.overrides.entrySet().stream()
      .map(entry -> new PlayerOption(
        entry.getValue().config(),
        entry.getKey(),
        null,
        Component.literal(entry.getValue().title())
      ))
      .toList();

    List<PlayerOption> options = new ArrayList<>(storedOptions);

    if (player != null && player.level() != null) {
      // Add all listed online players that aren't stored yet
      for (var info : player.connection.getListedOnlinePlayers()) {
        var uuid = info.getProfile().id();
        if (options.stream().anyMatch(o -> o.uuid().equals(uuid))) {
          continue;
        }
        var onlinePlayer = player.level().getPlayerByUUID(uuid);
        options.add(new PlayerOption(
          ModConfig.INSTANCE.overrides.containsKey(uuid)
            ? ModConfig.INSTANCE.overrides.get(uuid).config()
            : new ArmorConfig(),
          uuid,
          onlinePlayer instanceof AbstractClientPlayer abstractPlayer ? abstractPlayer : null,
          Component.literal(info.getProfile().name())
        ));
      }
    }

    return new VisibleScreen(new ScreenRoot(false, null, globalOption, options), parent);
  }
}

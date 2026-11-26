package com.alpoyy.visible.config;

import com.alpoyy.visible.Visible;
import com.alpoyy.visible.util.CombatLogger;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.UUID;

/**
 * Client-side configuration. Loaded with plain Gson so that a corrupted or
 * hand-edited file can never crash the game - values are validated in
 * {@link #ensureValid()} and the file is re-written right after loading.
 */
public class ModConfig {
  public static final int DEFAULT_ACCENT_COLOR = 0x4FD8EB;

  public static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve(Visible.MODID + ".json");

  // NOTE: GSON must be declared before INSTANCE - loading touches it during
  // class initialization.
  private static final Gson GSON = new GsonBuilder()
    .setPrettyPrinting() // Makes the json use new lines instead of being a "one-liner"
    .serializeNulls() // Makes fields with `null` value to be written as well.
    .disableHtmlEscaping() // We'll be able to use custom chars without them being saved differently
    .create();

  public static ModConfig INSTANCE = loadConfigFile(CONFIG_FILE);

  public boolean globalEnabled = true;
  public boolean overridesEnabledInServerMode = false;
  public float combatCooldown = 16;
  public float fadeOutTime = 2;
  /** Accent color of the Crystal Glass interface as 0xRRGGBB. */
  public int accentColor = DEFAULT_ACCENT_COLOR;
  public ArmorConfig global = new ArmorConfig();
  public HashMap<UUID, LocalOverride> overrides = new HashMap<>();

  /**
   * Applies a change to the config and persists it immediately.
   */
  public void update(Runnable change) {
    change.run();
    save();
  }

  public ArmorConfig getOverrideOrGlobal(UUID uuid) {
    var client = Minecraft.getInstance();

    boolean serverAvailable = com.alpoyy.visible.VisibleClient.serverConfig != null && client.level != null;
    boolean useClientValues = overridesEnabledInServerMode || !serverAvailable;

    if (useClientValues) {
      var override = overrides.get(uuid);

      if (override != null) {
        return override.config();
      }
    }

    if (serverAvailable) {
      var player = client.level.getPlayerByUUID(uuid);

      if (player != null) {
        var config = player.getComponent(com.alpoyy.visible.Components.ARMOR_CONFIG).getConfig();

        if (!config.equals(ArmorConfig.VANILLA_VALUES)) {
          return config;
        }
      }
    }

    if (useClientValues) {
      return global;
    }

    return ArmorConfig.VANILLA_VALUES;
  }

  public ArmorConfig getApplicable(UUID uuid) {
    if (!globalEnabled) {
      return ArmorConfig.VANILLA_VALUES;
    }

    var applicable = getOverrideOrGlobal(uuid);
    if (applicable.showInCombat && CombatLogger.INSTANCE.isInCombat(uuid)) {
      return ArmorConfig.VANILLA_VALUES;
    }

    applicable = applicable.copy();

    var level = Minecraft.getInstance().level;
    if (applicable.forceElytraWhenFlying && level != null) {
      var player = level.getPlayerByUUID(uuid);
      if (player != null && player.isFallFlying()) {
        applicable.elytra = ArmorConfig.PieceConfig.VANILLA_VALUES;
      }
    }

    return applicable;
  }

  @Nullable
  public ArmorConfig getOverride(UUID uuid) {
    var override = overrides.get(uuid);
    return override == null ? null : override.config();
  }

  public void deleteOverride(UUID uuid) {
    overrides.remove(uuid);
  }

  public void ensureValid() {
    if (combatCooldown < 0) {
      combatCooldown = 0;
    }
    if (fadeOutTime < 0) {
      fadeOutTime = 0;
    }
    if (fadeOutTime > combatCooldown) {
      fadeOutTime = combatCooldown;
    }

    global.ensureValid();
    // Fix to remove old overrides entries
    overrides.entrySet().removeIf(o -> o.getValue() == null || o.getValue().config() == null || o.getValue().title() == null);
    overrides.values().forEach(o -> o.config().ensureValid());

    save();
  }

  /**
   * Resets every setting to its default value.
   */
  public void resetAll() {
    globalEnabled = true;
    overridesEnabledInServerMode = false;
    combatCooldown = 16;
    fadeOutTime = 2;
    accentColor = DEFAULT_ACCENT_COLOR;
    global.clear();
    overrides.clear();
    save();
  }

  public record LocalOverride(String title, ArmorConfig config) {
  }

  /**
   * Loads the config file. Missing or corrupted files fall back to defaults
   * instead of throwing, so a broken config can never crash the game.
   */
  private static ModConfig loadConfigFile(Path file) {
    ModConfig config = null;

    if (Files.exists(file)) {
      // An existing config is present, we should use its values
      try (BufferedReader fileReader = new BufferedReader(
        new InputStreamReader(new FileInputStream(file.toFile()), StandardCharsets.UTF_8)
      )) {
        // Parses the config file and puts the values into config object
        config = GSON.fromJson(fileReader, ModConfig.class);
      } catch (IOException | com.google.gson.JsonParseException e) {
        Visible.LOGGER.error("Could not read the Visible config, falling back to defaults", e);
      }
    }
    // gson.fromJson() can return null if file is empty
    if (config == null) {
      config = new ModConfig();
    }

    // Guard against config files written by other/older versions
    if (config.global == null) {
      config.global = new ArmorConfig();
    }
    if (config.overrides == null) {
      config.overrides = new HashMap<>();
    }
    if ((config.accentColor & 0xFF000000) != 0) {
      config.accentColor &= 0xFFFFFF;
    }

    // Saves the file in order to write new fields if they were added
    config.save();
    return config;
  }

  public void save() {
    saveConfigFile(CONFIG_FILE, this);
  }

  /**
   * Saves the given config to the given file.
   */
  private static void saveConfigFile(Path file, @NotNull ModConfig config) {
    try (Writer writer = new OutputStreamWriter(new FileOutputStream(file.toFile()), StandardCharsets.UTF_8)) {
      GSON.toJson(config, writer);
    } catch (IOException e) {
      Visible.LOGGER.error("Could not save the Visible config", e);
    }
  }
}

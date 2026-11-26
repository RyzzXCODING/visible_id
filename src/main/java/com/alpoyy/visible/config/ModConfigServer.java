package com.alpoyy.visible.config;

import com.alpoyy.visible.Visible;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfigServer {
  public static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve(Visible.MODID + "-server.json");
  public static ModConfigServer INSTANCE;

  private static final Gson GSON = new GsonBuilder()
    .setPrettyPrinting() // Makes the json use new lines instead of being a "one-liner"
    .serializeNulls() // Makes fields with `null` value to be written as well.
    .disableHtmlEscaping() // We'll be able to use custom chars without them being saved differently
    .create();

  public SyncedModConfig synced = new SyncedModConfig(false, false, false);

  public static void load() {
    INSTANCE = loadConfigFile(CONFIG_FILE);
  }

  public void save() {
    saveConfigFile(CONFIG_FILE, this);
  }

  /**
   * Loads config file.
   *
   * @param file file to load the config file from.
   * @return ConfigManager object
   */
  private static ModConfigServer loadConfigFile(Path file) {
    ModConfigServer config = null;

    if (Files.exists(file)) {
      // An existing config is present, we should use its values
      try (BufferedReader fileReader = new BufferedReader(
        new InputStreamReader(new FileInputStream(file.toFile()), StandardCharsets.UTF_8)
      )) {
        // Parses the config file and puts the values into config object
        config = GSON.fromJson(fileReader, ModConfigServer.class);
      } catch (IOException | com.google.gson.JsonParseException e) {
        Visible.LOGGER.error("Problem occurred when trying to load the Visible server config, using defaults", e);
      }
    }
    // gson.fromJson() can return null if file is empty
    if (config == null) {
      config = new ModConfigServer();
    }

    // Guard against config files written by other/older versions
    if (config.synced == null) {
      config.synced = new SyncedModConfig(false, false, false);
    }

    // Saves the file in order to write new fields if they were added
    config.save();
    return config;
  }

  /**
   * Saves the config to the given file.
   *
   * @param file file to save config to
   */
  private static void saveConfigFile(Path file, ModConfigServer config) {
    try (Writer writer = new OutputStreamWriter(new FileOutputStream(file.toFile()), StandardCharsets.UTF_8)) {
      GSON.toJson(config, writer);
    } catch (IOException e) {
      Visible.LOGGER.error("Could not save the Visible server config", e);
    }
  }
}

package com.lapismc.auth.config;

import com.lapismc.auth.LapisAuthPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class ConfigManager {
    private final LapisAuthPlugin plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private FileConfiguration messages;

    public ConfigManager(LapisAuthPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        File msgFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!msgFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messages = YamlConfiguration.loadConfiguration(msgFile);
    }

    public Component mm(String raw) {
        String prefix = messages.getString("prefix", "");
        return miniMessage.deserialize(prefix + raw);
    }

    public Component mmRaw(String raw) {
        return miniMessage.deserialize(raw);
    }

    public String getMessage(String path) {
        return messages.getString(path, "");
    }
}

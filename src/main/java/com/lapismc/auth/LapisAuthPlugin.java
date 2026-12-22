package com.lapismc.auth;

import com.lapismc.auth.auth.AuthManager;
import com.lapismc.auth.commands.AuthCommands;
import com.lapismc.auth.config.ConfigManager;
import com.lapismc.auth.listeners.AuthListener;
import org.bukkit.plugin.java.JavaPlugin;

public class LapisAuthPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private AuthManager authManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.authManager = new AuthManager(this);

        AuthCommands commands = new AuthCommands(this);
        getCommand("register").setExecutor(commands);
        getCommand("login").setExecutor(commands);
        getCommand("changepassword").setExecutor(commands);
        getCommand("authreload").setExecutor(commands);

        getServer().getPluginManager().registerEvents(new AuthListener(this), this);
        getLogger().info("LapisAuth enabled!");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public AuthManager getAuthManager() {
        return authManager;
    }
}

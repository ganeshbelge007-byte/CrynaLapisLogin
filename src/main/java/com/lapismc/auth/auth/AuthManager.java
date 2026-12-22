package com.lapismc.auth.auth;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.lapismc.auth.LapisAuthPlugin;
import net.kyori.adventure.title.Title;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AuthManager {
    private final LapisAuthPlugin plugin;
    private final File dataFile;
    private final YamlConfiguration dataConfig;

    private final Map<UUID, Boolean> authenticated = new HashMap<>();
    private final Map<UUID, Integer> attempts = new HashMap<>();

    public AuthManager(LapisAuthPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "users.yml");
        this.dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    public boolean isRegistered(UUID uuid) {
        return dataConfig.contains("users." + uuid + ".hash");
    }

    public boolean isAuthenticated(UUID uuid) {
        return authenticated.getOrDefault(uuid, false);
    }

    public void setAuthenticated(UUID uuid, boolean auth) {
        authenticated.put(uuid, auth);
        if (auth) attempts.remove(uuid);
    }

    public boolean register(Player player, String password) {
        UUID uuid = player.getUniqueId();
        if (isRegistered(uuid)) return false;

        String hash = BCrypt.withDefaults().hashToString(12, password.toCharArray());
        dataConfig.set("users." + uuid + ".name", player.getName());
        dataConfig.set("users." + uuid + ".hash", hash);
        dataConfig.set("users." + uuid + ".last-ip", addressIp(player));
        dataConfig.set("users." + uuid + ".last-login", System.currentTimeMillis());
        save();

        setAuthenticated(uuid, true);
        return true;
    }

    public boolean login(Player player, String password) {
        UUID uuid = player.getUniqueId();
        String hash = dataConfig.getString("users." + uuid + ".hash");
        if (hash == null) return false;

        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), hash);
        if (!result.verified) {
            int next = attempts.getOrDefault(uuid, 0) + 1;
            attempts.put(uuid, next);
            return false;
        }

        dataConfig.set("users." + uuid + ".last-ip", addressIp(player));
        dataConfig.set("users." + uuid + ".last-login", System.currentTimeMillis());
        save();
        setAuthenticated(uuid, true);
        return true;
    }

    public boolean changePassword(Player player, String oldPass, String newPass) {
        if (!login(player, oldPass)) return false;
        String hash = BCrypt.withDefaults().hashToString(12, newPass.toCharArray());
        dataConfig.set("users." + player.getUniqueId() + ".hash", hash);
        save();
        return true;
    }

    public boolean canResumeSession(Player player) {
        if (!plugin.getConfig().getBoolean("session.enabled", true)) return false;
        UUID uuid = player.getUniqueId();
        String lastIp = dataConfig.getString("users." + uuid + ".last-ip", "");
        long lastLogin = dataConfig.getLong("users." + uuid + ".last-login", 0L);
        long maxAgeMs = plugin.getConfig().getLong("session.timeout-minutes", 30) * 60_000L;

        return addressIp(player).equals(lastIp) && (System.currentTimeMillis() - lastLogin) <= maxAgeMs;
    }

    public int getAttempts(UUID uuid) {
        return attempts.getOrDefault(uuid, 0);
    }

    public void sendAuthPrompt(Player player) {
        boolean registered = isRegistered(player.getUniqueId());
        String base = registered ? "login-prompt" : "register-prompt";

        player.sendMessage(plugin.getConfigManager().mm(plugin.getConfigManager().getMessage(base + ".chat")));

        if (plugin.getConfig().getBoolean("titles.enabled", true)) {
            Title.Times times = Title.Times.times(
                Duration.ofMillis(plugin.getConfig().getLong("titles.fade-in-ticks", 10) * 50L),
                Duration.ofMillis(plugin.getConfig().getLong("titles.stay-ticks", 200) * 50L),
                Duration.ofMillis(plugin.getConfig().getLong("titles.fade-out-ticks", 20) * 50L)
            );
            Title title = Title.title(
                plugin.getConfigManager().mmRaw(plugin.getConfigManager().getMessage(base + ".title")),
                plugin.getConfigManager().mmRaw(plugin.getConfigManager().getMessage(base + ".subtitle")),
                times
            );
            player.showTitle(title);
        }
    }

    private String addressIp(Player player) {
        return player.getAddress() != null ? player.getAddress().getAddress().getHostAddress() : "";
    }

    private void save() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save users.yml: " + e.getMessage());
        }
    }
}

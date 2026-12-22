package com.lapismc.auth.commands;

import com.lapismc.auth.LapisAuthPlugin;
import net.kyori.adventure.title.Title;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AuthCommands implements CommandExecutor {
    private final LapisAuthPlugin plugin;

    public AuthCommands(LapisAuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = command.getName().toLowerCase();

        if (name.equals("authreload")) {
            if (!sender.hasPermission("lapisauth.admin")) return true;
            plugin.getConfigManager().reload();
            sender.sendMessage(plugin.getConfigManager().mm("<green>Reloaded config & messages.</green>"));
            return true;
        }

        if (!(sender instanceof Player player)) return true;
        var auth = plugin.getAuthManager();
        var cfg = plugin.getConfigManager();
        int minLen = plugin.getConfig().getInt("security.min-password-length", 6);
        int maxAttempts = plugin.getConfig().getInt("security.max-attempts", 5);

        switch (name) {
            case "register" -> {
                if (auth.isRegistered(player.getUniqueId())) {
                    player.sendMessage(cfg.mm(cfg.getMessage("already-registered")));
                    return true;
                }
                if (args.length < 2 || !args[0].equals(args[1])) {
                    player.sendMessage(cfg.mm(cfg.getMessage("password-mismatch")));
                    return true;
                }
                if (args[0].length() < minLen) {
                    player.sendMessage(cfg.mm("<red>Password must be at least " + minLen + " chars.</red>"));
                    return true;
                }
                auth.register(player, args[0]);
                player.clearTitle();
                player.sendMessage(cfg.mm(cfg.getMessage("register-success")));
            }
            case "login" -> {
                if (!auth.isRegistered(player.getUniqueId())) {
                    player.sendMessage(cfg.mm(cfg.getMessage("not-registered")));
                    return true;
                }
                if (args.length < 1) return false;
                if (auth.login(player, args[0])) {
                    player.clearTitle();
                    player.sendMessage(cfg.mm(cfg.getMessage("login-success")));
                } else {
                    int left = Math.max(0, maxAttempts - auth.getAttempts(player.getUniqueId()));
                    player.sendMessage(cfg.mm(cfg.getMessage("wrong-password").replace("%attempts%", String.valueOf(left))));
                    if (left == 0) {
                        player.kick(cfg.mmRaw("<red>Too many failed login attempts.</red>"));
                    }
                }
            }
            case "changepassword" -> {
                if (!auth.isAuthenticated(player.getUniqueId())) {
                    auth.sendAuthPrompt(player);
                    return true;
                }
                if (args.length < 2) return false;
                if (auth.changePassword(player, args[0], args[1])) {
                    player.sendMessage(cfg.mm(cfg.getMessage("password-changed")));
                } else {
                    player.sendMessage(cfg.mm(cfg.getMessage("wrong-password").replace("%attempts%", "N/A")));
                }
            }
        }
        return true;
    }
}

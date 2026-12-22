package com.lapismc.auth.listeners;

import com.lapismc.auth.LapisAuthPlugin;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class AuthListener implements Listener {
    private final LapisAuthPlugin plugin;

    public AuthListener(LapisAuthPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var auth = plugin.getAuthManager();

        if (auth.isRegistered(player.getUniqueId()) && auth.canResumeSession(player)) {
            auth.setAuthenticated(player.getUniqueId(), true);
            player.sendMessage(plugin.getConfigManager().mm(plugin.getConfigManager().getMessage("login-success")));
            return;
        }

        auth.setAuthenticated(player.getUniqueId(), false);
        auth.sendAuthPrompt(player);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getAuthManager().isAuthenticated(event.getPlayer().getUniqueId())) {
            if (!event.getFrom().toVector().equals(event.getTo().toVector())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        if (!plugin.getAuthManager().isAuthenticated(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
            plugin.getAuthManager().sendAuthPrompt(event.getPlayer());
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (plugin.getAuthManager().isAuthenticated(event.getPlayer().getUniqueId())) return;
        String cmd = event.getMessage().split(" ")[0].toLowerCase();
        if (!cmd.equals("/login") && !cmd.equals("/register")) {
            event.setCancelled(true);
            plugin.getAuthManager().sendAuthPrompt(event.getPlayer());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getAuthManager().setAuthenticated(event.getPlayer().getUniqueId(), false);
    }
}

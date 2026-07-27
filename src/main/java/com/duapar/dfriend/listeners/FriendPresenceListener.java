package com.duapar.dfriend.listeners;

import com.duapar.dfriend.manager.FriendManager;
import com.duapar.dfriend.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class FriendPresenceListener implements Listener {

    private final FriendManager friendManager;

    public FriendPresenceListener(FriendManager friendManager) {
        this.friendManager = friendManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        notifyFriends(event.getPlayer(), ChatColor.GREEN + event.getPlayer().getName() + ChatColor.GRAY + " est en ligne.");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        notifyFriends(event.getPlayer(), ChatColor.RED + event.getPlayer().getName() + ChatColor.GRAY + " s'est déconnecté.");
    }

    private void notifyFriends(Player player, String message) {
        for (UUID friendId : friendManager.getFriends(player.getUniqueId())) {
            Player friend = Bukkit.getPlayer(friendId);
            if (friend != null) {
                Msg.send(friend, message);
            }
        }
    }
}

package com.duapar.dfriend;

import com.duapar.dfriend.commands.FriendCommand;
import com.duapar.dfriend.integration.DAPIHook;
import com.duapar.dfriend.listeners.FriendPresenceListener;
import com.duapar.dfriend.manager.FriendManager;
import com.duapar.dfriend.storage.FriendStorage;
import com.duapar.dfriend.storage.MySQLFriendStorage;
import com.duapar.dfriend.storage.YamlFriendStorage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class DFriend extends JavaPlugin {

    private FriendStorage storage;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        String storageType = getConfig().getString("storage.type", "local");
        if ("mysql".equalsIgnoreCase(storageType)) {
            storage = new MySQLFriendStorage(this,
                    getConfig().getString("storage.mysql.host", "localhost"),
                    getConfig().getInt("storage.mysql.port", 3306),
                    getConfig().getString("storage.mysql.database", "dfriend"),
                    getConfig().getString("storage.mysql.username", "root"),
                    getConfig().getString("storage.mysql.password", ""),
                    getConfig().getBoolean("storage.mysql.useSSL", false));
        } else {
            storage = new YamlFriendStorage(getDataFolder(), getLogger());
        }

        try {
            storage.init();
        } catch (Exception e) {
            getLogger().severe("Impossible d'initialiser le stockage (" + storageType + "): " + e.getMessage());
            getLogger().severe("Le plugin va se désactiver.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        FriendManager friendManager = new FriendManager(storage);
        friendManager.loadConfig(getConfig());
        try {
            friendManager.seed(storage.loadAll());
        } catch (Exception e) {
            getLogger().severe("Erreur lors du chargement des amitiés existantes: " + e.getMessage());
        }

        FriendCommand friendCommand = new FriendCommand(friendManager);
        PluginCommand friend = getCommand("friend");
        if (friend != null) {
            friend.setExecutor(friendCommand);
            friend.setTabCompleter(friendCommand);
        }

        getServer().getPluginManager().registerEvents(new FriendPresenceListener(friendManager), this);

        if (getServer().getPluginManager().isPluginEnabled("DAPI")) {
            DAPIHook.registerPlugin(this);
        }

        getLogger().info("DFriend activé (stockage: " + storageType + ").");
    }

    @Override
    public void onDisable() {
        if (storage != null) {
            storage.close();
        }
    }
}

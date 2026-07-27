package com.duapar.dfriend.storage;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class YamlFriendStorage implements FriendStorage {

    private final File file;
    private final Logger logger;
    private YamlConfiguration config;

    public YamlFriendStorage(File dataFolder, Logger logger) {
        this.file = new File(new File(dataFolder, "data"), "friends.yml");
        this.logger = logger;
    }

    @Override
    public void init() throws IOException {
        File dir = file.getParentFile();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Impossible de créer le dossier de données " + dir);
        }
        if (!file.exists() && !file.createNewFile()) {
            throw new IOException("Impossible de créer " + file);
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    public Map<UUID, Set<UUID>> loadAll() {
        Map<UUID, Set<UUID>> result = new HashMap<>();
        ConfigurationSection root = config.getConfigurationSection("friends");
        if (root == null) {
            return result;
        }
        for (String uuidStr : root.getKeys(false)) {
            try {
                UUID playerId = UUID.fromString(uuidStr);
                List<String> friendStrs = root.getStringList(uuidStr);
                Set<UUID> friends = friendStrs.stream().map(UUID::fromString).collect(Collectors.toSet());
                result.put(playerId, new HashSet<>(friends));
            } catch (IllegalArgumentException e) {
                logger.log(Level.WARNING, "UUID invalide ignoré dans friends.yml: " + uuidStr);
            }
        }
        return result;
    }

    @Override
    public synchronized void addFriendship(UUID playerId, UUID friendId) {
        addOneWay(playerId, friendId);
        addOneWay(friendId, playerId);
        save();
    }

    private void addOneWay(UUID playerId, UUID friendId) {
        List<String> current = config.getStringList("friends." + playerId);
        if (!current.contains(friendId.toString())) {
            current.add(friendId.toString());
        }
        config.set("friends." + playerId, current);
    }

    @Override
    public synchronized void removeFriendship(UUID playerId, UUID friendId) {
        removeOneWay(playerId, friendId);
        removeOneWay(friendId, playerId);
        save();
    }

    private void removeOneWay(UUID playerId, UUID friendId) {
        List<String> current = config.getStringList("friends." + playerId);
        current.remove(friendId.toString());
        config.set("friends." + playerId, current);
    }

    @Override
    public void close() {
        save();
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Impossible de sauvegarder " + file, e);
        }
    }
}

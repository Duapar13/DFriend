package com.duapar.dfriend.storage;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public class MySQLFriendStorage implements FriendStorage {

    private final JavaPlugin plugin;
    private final String url;
    private final String username;
    private final String password;

    private Connection connection;

    public MySQLFriendStorage(JavaPlugin plugin, String host, int port, String database,
                               String username, String password, boolean useSSL) {
        this.plugin = plugin;
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=" + useSSL + "&allowPublicKeyRetrieval=true&autoReconnect=true";
        this.username = username;
        this.password = password;
    }

    @Override
    public void init() throws Exception {
        Class.forName(com.mysql.cj.jdbc.Driver.class.getName());
        connect();
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS dfriend_friends (" +
                    "player_uuid VARCHAR(36) NOT NULL," +
                    "friend_uuid VARCHAR(36) NOT NULL," +
                    "PRIMARY KEY (player_uuid, friend_uuid))");
        }
    }

    private void connect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, username, password);
        }
    }

    @Override
    public Map<UUID, Set<UUID>> loadAll() throws SQLException {
        Map<UUID, Set<UUID>> result = new HashMap<>();
        connect();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT player_uuid, friend_uuid FROM dfriend_friends")) {
            while (rs.next()) {
                UUID playerId = UUID.fromString(rs.getString("player_uuid"));
                UUID friendId = UUID.fromString(rs.getString("friend_uuid"));
                result.computeIfAbsent(playerId, k -> new HashSet<>()).add(friendId);
            }
        }
        return result;
    }

    @Override
    public void addFriendship(UUID playerId, UUID friendId) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                connect();
                insertOneWay(playerId, friendId);
                insertOneWay(friendId, playerId);
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Erreur MySQL lors de l'ajout d'amitié " + playerId + "/" + friendId, e);
            }
        });
    }

    private void insertOneWay(UUID playerId, UUID friendId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT IGNORE INTO dfriend_friends (player_uuid, friend_uuid) VALUES (?, ?)")) {
            ps.setString(1, playerId.toString());
            ps.setString(2, friendId.toString());
            ps.executeUpdate();
        }
    }

    @Override
    public void removeFriendship(UUID playerId, UUID friendId) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                connect();
                try (PreparedStatement ps = connection.prepareStatement(
                        "DELETE FROM dfriend_friends WHERE (player_uuid = ? AND friend_uuid = ?) OR (player_uuid = ? AND friend_uuid = ?)")) {
                    ps.setString(1, playerId.toString());
                    ps.setString(2, friendId.toString());
                    ps.setString(3, friendId.toString());
                    ps.setString(4, playerId.toString());
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Erreur MySQL lors du retrait d'amitié " + playerId + "/" + friendId, e);
            }
        });
    }

    @Override
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Erreur lors de la fermeture de la connexion MySQL", e);
        }
    }
}

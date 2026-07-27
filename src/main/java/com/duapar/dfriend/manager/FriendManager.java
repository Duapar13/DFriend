package com.duapar.dfriend.manager;

import com.duapar.dfriend.model.FriendRequest;
import com.duapar.dfriend.storage.FriendStorage;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class FriendManager {

    private final FriendStorage storage;
    private final Map<UUID, Set<UUID>> friends = new HashMap<>();
    private final Map<UUID, FriendRequest> pendingByTarget = new HashMap<>();

    private int requestTimeoutSeconds;

    public FriendManager(FriendStorage storage) {
        this.storage = storage;
    }

    public void loadConfig(FileConfiguration cfg) {
        this.requestTimeoutSeconds = Math.max(5, cfg.getInt("friend.request-timeout-seconds", 60));
    }

    public void seed(Map<UUID, Set<UUID>> loaded) {
        friends.clear();
        friends.putAll(loaded);
    }

    public boolean areFriends(UUID a, UUID b) {
        Set<UUID> set = friends.get(a);
        return set != null && set.contains(b);
    }

    public Set<UUID> getFriends(UUID playerId) {
        return friends.getOrDefault(playerId, Set.of());
    }

    public FriendRequest request(Player from, Player to) {
        if (from.getUniqueId().equals(to.getUniqueId())) {
            throw new FriendException("Tu ne peux pas t'ajouter toi-même.");
        }
        if (areFriends(from.getUniqueId(), to.getUniqueId())) {
            throw new FriendException(to.getName() + " est déjà dans ta liste d'amis.");
        }
        FriendRequest requestModel = new FriendRequest(from.getUniqueId(), from.getName(),
                System.currentTimeMillis() + requestTimeoutSeconds * 1000L);
        pendingByTarget.put(to.getUniqueId(), requestModel);
        return requestModel;
    }

    public FriendRequest deny(UUID targetId) {
        FriendRequest request = pendingByTarget.remove(targetId);
        if (request == null || request.isExpired()) {
            throw new FriendException("Tu n'as aucune demande d'ami en attente.");
        }
        return request;
    }

    public FriendRequest accept(Player target) {
        FriendRequest request = pendingByTarget.remove(target.getUniqueId());
        if (request == null || request.isExpired()) {
            throw new FriendException("Tu n'as aucune demande d'ami en attente.");
        }
        addFriendship(request.getFromId(), target.getUniqueId());
        return request;
    }

    private void addFriendship(UUID a, UUID b) {
        friends.computeIfAbsent(a, k -> new HashSet<>()).add(b);
        friends.computeIfAbsent(b, k -> new HashSet<>()).add(a);
        storage.addFriendship(a, b);
    }

    public void remove(UUID playerId, UUID friendId) {
        if (!areFriends(playerId, friendId)) {
            throw new FriendException("Ce joueur n'est pas dans ta liste d'amis.");
        }
        Set<UUID> setA = friends.get(playerId);
        if (setA != null) {
            setA.remove(friendId);
        }
        Set<UUID> setB = friends.get(friendId);
        if (setB != null) {
            setB.remove(playerId);
        }
        storage.removeFriendship(playerId, friendId);
    }

    public List<UUID> listFriends(UUID playerId) {
        return new ArrayList<>(getFriends(playerId));
    }
}

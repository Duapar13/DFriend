package com.duapar.dfriend.storage;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public interface FriendStorage {

    void init() throws Exception;

    /** Charge toutes les relations d'amitié connues (déjà symétriques : A->B implique B->A en base). */
    Map<UUID, Set<UUID>> loadAll() throws Exception;

    void addFriendship(UUID playerId, UUID friendId);

    void removeFriendship(UUID playerId, UUID friendId);

    void close();
}

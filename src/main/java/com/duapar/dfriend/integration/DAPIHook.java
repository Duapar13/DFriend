package com.duapar.dfriend.integration;

import com.duapar.dapi.DAPI;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * DFriend ne fournit aucun service DAPI et n'en consomme aucun - il se
 * contente de s'enregistrer pour apparaître dans /dapi list.
 */
public final class DAPIHook {

    private DAPIHook() {
    }

    public static void registerPlugin(JavaPlugin plugin) {
        DAPI.registerPlugin(plugin);
    }
}

package com.gameplatform.core;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class GameRegistry {
    private static final Map<String, GamePlugin> games = new LinkedHashMap<>();

    private GameRegistry() {
    }

    public static void register(GamePlugin plugin) {
        games.put(plugin.getMode().toUpperCase(), plugin);
    }

    public static void clear() {
        games.clear();
    }

    public static GameInterface createGame(String mode) {
        GamePlugin plugin = games.get(mode.toUpperCase());
        if (plugin == null) {
            throw new IllegalArgumentException("Unknown game mode: " + mode);
        }

        try {
            return plugin.getGameClass().getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to create game: " + mode, e);
        }
    }

    public static Set<String> getAvailableGames() {
        return Collections.unmodifiableSet(games.keySet());
    }

    public static Collection<GamePlugin> getPlugins() {
        return Collections.unmodifiableCollection(games.values());
    }

    public static GamePlugin getPlugin(String mode) {
        return games.get(mode.toUpperCase());
    }

    public static boolean isGameAvailable(String mode) {
        return games.containsKey(mode.toUpperCase());
    }
}


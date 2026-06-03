package com.gameplatform.core;

import com.gameplatform.games.BuiltInGamePlugins;

import java.util.ArrayList;
import java.util.List;

public final class GameFactory {
    private static boolean initialized = false;

    private GameFactory() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        BuiltInGamePlugins.registerAll();
        initialized = true;
    }

    public static GameInterface createGame(String mode) {
        initializeIfNeeded();
        return GameRegistry.createGame(mode);
    }

    public static boolean isGameAvailable(String mode) {
        initializeIfNeeded();
        return GameRegistry.isGameAvailable(mode);
    }

    public static List<String> getAvailableModes() {
        initializeIfNeeded();
        return new ArrayList<>(GameRegistry.getAvailableGames());
    }

    public static List<String> getDefaultModes() {
        initializeIfNeeded();
        List<String> modes = new ArrayList<>();
        for (GamePlugin plugin : GameRegistry.getPlugins()) {
            if (plugin.isDefaultEnabled()) {
                modes.add(plugin.getMode());
            }
        }
        return modes;
    }

    public static List<GamePlugin> getPlugins() {
        initializeIfNeeded();
        return new ArrayList<>(GameRegistry.getPlugins());
    }

    public static GamePlugin getPlugin(String mode) {
        initializeIfNeeded();
        return GameRegistry.getPlugin(mode);
    }

    private static void initializeIfNeeded() {
        if (!initialized) {
            initialize();
        }
    }
}


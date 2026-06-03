package com.gameplatform.games;

import com.gameplatform.core.GameRegistry;
import com.gameplatform.games.chess.ChessPlugin;
import com.gameplatform.games.minesweeper.MinesweeperPlugin;
import com.gameplatform.games.peace.PeacePlugin;
import com.gameplatform.games.reversi.ReversiPlugin;

public final class BuiltInGamePlugins {
    private BuiltInGamePlugins() {
    }

    public static void registerAll() {
        GameRegistry.register(new PeacePlugin());
        GameRegistry.register(new ReversiPlugin());
        GameRegistry.register(new MinesweeperPlugin());
        GameRegistry.register(new ChessPlugin());
    }
}

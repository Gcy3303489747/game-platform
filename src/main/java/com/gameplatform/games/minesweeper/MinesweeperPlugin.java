package com.gameplatform.games.minesweeper;

import com.gameplatform.games.AbstractGuiGamePlugin;
import com.gameplatform.gui.render.MinesweeperRenderer;

public class MinesweeperPlugin extends AbstractGuiGamePlugin {
    public MinesweeperPlugin() {
        super("MINESWEEPER", MinesweeperGame.class, MinesweeperRenderer::new, "1a", "1b", "f 1c", "2a");
    }
}

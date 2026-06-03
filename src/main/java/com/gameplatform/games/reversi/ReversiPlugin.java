package com.gameplatform.games.reversi;

import com.gameplatform.games.AbstractGuiGamePlugin;
import com.gameplatform.gui.render.DiskGameRenderer;

public class ReversiPlugin extends AbstractGuiGamePlugin {
    public ReversiPlugin() {
        super("REVERSI", ReversiGame.class, DiskGameRenderer::new, "D3", "C3", "C4", "E3");
    }
}

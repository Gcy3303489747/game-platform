package com.gameplatform.games.chess;

import com.gameplatform.games.AbstractGuiGamePlugin;
import com.gameplatform.gui.render.ChessRenderer;

public class ChessPlugin extends AbstractGuiGamePlugin {
    public ChessPlugin() {
        super("CHESS", ChessGame.class, ChessRenderer::new,
                "m e2 e4", "m e7 e5", "m g1 f3", "m b8 c6", "m f1 c4", "m g8 f6");
    }
}

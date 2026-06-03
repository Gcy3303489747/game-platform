package com.gameplatform.games.peace;

import com.gameplatform.games.AbstractGuiGamePlugin;
import com.gameplatform.gui.render.DiskGameRenderer;

public class PeacePlugin extends AbstractGuiGamePlugin {
    public PeacePlugin() {
        super("PEACE", PeaceGame.class, DiskGameRenderer::new, "C4", "F4", "C5", "F5");
    }
}

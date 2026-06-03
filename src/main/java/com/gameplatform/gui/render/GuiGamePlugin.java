package com.gameplatform.gui.render;

import com.gameplatform.core.GamePlugin;

public interface GuiGamePlugin extends GamePlugin {
    GameRenderer createRenderer();
}


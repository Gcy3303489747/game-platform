package com.gameplatform.gui.render;

import com.gameplatform.core.GameInterface;
import javafx.scene.Node;

public interface GameRenderer {
    boolean supports(GameInterface game);

    Node render(GameInterface game, GameRenderContext context);
}



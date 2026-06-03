package com.gameplatform.gui.render;

import com.gameplatform.core.GameInterface;
import com.gameplatform.core.GamePlugin;
import javafx.scene.Node;
import javafx.scene.control.Label;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class GameRendererRegistry {
    private final List<GameRenderer> renderers = new ArrayList<>();

    public static GameRendererRegistry fromPlugins(Collection<GamePlugin> plugins) {
        GameRendererRegistry registry = new GameRendererRegistry();
        for (GamePlugin plugin : plugins) {
            if (plugin instanceof GuiGamePlugin) {
                registry.register(((GuiGamePlugin) plugin).createRenderer());
            }
        }
        return registry;
    }

    public void register(GameRenderer renderer) {
        renderers.add(renderer);
    }

    public GameRenderer findRenderer(GameInterface game) {
        for (GameRenderer renderer : renderers) {
            if (renderer.supports(game)) {
                return renderer;
            }
        }
        return new MissingRenderer();
    }

    private static class MissingRenderer implements GameRenderer {
        @Override
        public boolean supports(GameInterface game) {
            return true;
        }

        @Override
        public Node render(GameInterface game, GameRenderContext context) {
            return new Label("No GUI renderer registered for " + game.getMode());
        }
    }
}

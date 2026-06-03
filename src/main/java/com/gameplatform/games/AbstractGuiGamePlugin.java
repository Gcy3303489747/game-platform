package com.gameplatform.games;

import com.gameplatform.core.GameInterface;
import com.gameplatform.gui.render.GameRenderer;
import com.gameplatform.gui.render.GuiGamePlugin;

import java.util.Arrays;
import java.util.function.Supplier;

public abstract class AbstractGuiGamePlugin implements GuiGamePlugin {
    private final String mode;
    private final Class<? extends GameInterface> gameClass;
    private final Supplier<GameRenderer> rendererSupplier;
    private final String[] demoMoves;

    protected AbstractGuiGamePlugin(String mode, Class<? extends GameInterface> gameClass,
                                    Supplier<GameRenderer> rendererSupplier, String... demoMoves) {
        this.mode = mode;
        this.gameClass = gameClass;
        this.rendererSupplier = rendererSupplier;
        this.demoMoves = Arrays.copyOf(demoMoves, demoMoves.length);
    }

    @Override
    public String getMode() {
        return mode;
    }

    @Override
    public Class<? extends GameInterface> getGameClass() {
        return gameClass;
    }

    @Override
    public String[] getDemoMoves() {
        return Arrays.copyOf(demoMoves, demoMoves.length);
    }

    @Override
    public GameRenderer createRenderer() {
        return rendererSupplier.get();
    }
}

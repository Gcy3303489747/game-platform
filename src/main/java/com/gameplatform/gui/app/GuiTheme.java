package com.gameplatform.gui.app;

public final class GuiTheme {
    public static final int CELL_SIZE = 58;
    public static final int SIDEBAR_WIDTH = 280;
    public static final String FONT_FAMILY = "Segoe UI";
    public static final String ROOT_STYLE = "-fx-font-family: '" + FONT_FAMILY + "'; -fx-background-color: #f6f7f9;";
    public static final String PANEL_STYLE = "-fx-background-color: #ffffff; -fx-border-color: #d9dee7;";
    public static final String BUTTON_STYLE = "-fx-background-radius: 6; -fx-border-radius: 6; -fx-padding: 8 12;";
    public static final String PRIMARY_BUTTON_STYLE = BUTTON_STYLE
            + " -fx-background-color: #2563eb; -fx-text-fill: #ffffff;";

    private GuiTheme() {
    }
}



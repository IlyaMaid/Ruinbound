package com.aniki.ruinbound;

import com.badlogic.gdx.ScreenAdapter;

import static com.aniki.ruinbound.MenuInput.Action.*;

final class MainMenuScreen extends ScreenAdapter {
    private final Ruinbound app;

    MainMenuScreen(Ruinbound app) {
        this.app = app;
    }

    @Override public void show() {
        if (app.android) app.openMenu(28, NEW_GAME, CONTROLS, ABOUT);
        else app.openMenu(48, NEW_GAME, CONTROLS, ABOUT, EXIT);
    }

    @Override public void render(float delta) {
        app.ui.begin(false);
        app.ui.logo();
        if (!app.android) app.ui.caption("W / S — выбор     Enter — открыть", -208);
        app.ui.end();
    }
}

package com.aniki.ruinbound;

import com.badlogic.gdx.ScreenAdapter;

final class AboutScreen extends ScreenAdapter {
    private final Ruinbound app;

    AboutScreen(Ruinbound app) {
        this.app = app;
    }

    @Override public void show() {
        app.openMenu(-185, MenuInput.Action.BACK);
    }

    @Override public void render(float delta) {
        MenuRenderer ui = app.ui;
        ui.begin(false);
        ui.heading("Об игре", 184);
        ui.subheading("RUINBOUND", 115);
        ui.line("Action RPG с видом сверху", 80);
        ui.line("Пройди 12 комнат от лесных руин до замка.", 25);
        ui.line("Собирай оружие и победи трёх боссов,", -2);
        ui.line("включая коронованного мага.", -29);
        ui.subheading("Автор — IlyaMaid", -87);
        ui.line("Java · libGDX · OpenGL · Gradle", -120);
        ui.end();
    }
}

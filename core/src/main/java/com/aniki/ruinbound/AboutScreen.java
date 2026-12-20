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
        ui.portrait();
        ui.subheading("RUINBOUND", 60);
        ui.line("Action RPG с видом сверху", 30);
        ui.line("Пройди 12 комнат от руин до замка.", -12);
        ui.line("Собирай оружие и победи трёх боссов", -40);
        ui.line("во главе с Коронованным магом.", -68);
        ui.subheading("Автор — IlyaMaid", -106);
        ui.caption("Java · libGDX · OpenGL · Gradle", -134);
        ui.end();
    }
}

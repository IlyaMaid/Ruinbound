package com.aniki.ruinbound;

import com.badlogic.gdx.ScreenAdapter;

final class ControlsScreen extends ScreenAdapter {
    private final Ruinbound app;

    ControlsScreen(Ruinbound app) {
        this.app = app;
    }

    @Override public void show() {
        app.openMenu(-185, MenuInput.Action.BACK);
    }

    @Override public void render(float delta) {
        MenuRenderer ui = app.ui;
        ui.begin(false);
        ui.heading("Управление", 184);
        ui.subheading("ПК", 125);
        ui.line("WASD — движение · Q — смена оружия", 94);
        ui.line("E — удар · Стрелки — выстрел", 68);
        ui.line("F — взаимодействие", 42);
        ui.line("Esc — пауза · R — начать заново", 16);
        ui.subheading("Android", -28);
        ui.line("Слева — джойстик, справа — атака", -59);
        ui.line("Удерживай атаку для автонаведения", -85);
        ui.line("Нажми на слот, чтобы сменить оружие", -111);
        ui.line("Рядом с объектом появится кнопка действия", -137);
        ui.end();
    }
}

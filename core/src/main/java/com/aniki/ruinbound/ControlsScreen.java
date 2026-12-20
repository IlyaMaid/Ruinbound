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
        ui.subheading("Клавиатура", 124);
        ui.line("WASD — движение    Q — смена оружия", 94);
        ui.line("E — удар    Стрелки — выстрел", 67);
        ui.line("F — взаимодействие", 40);
        ui.line("Esc — пауза    R — начать заново", 13);
        ui.subheading("Сенсорный экран", -26);
        ui.line("Слева джойстик, справа атака.", -56);
        ui.line("Удерживай атаку для автонаведения.", -82);
        ui.line("Коснись слота для смены оружия.", -108);
        ui.line("Кнопка действия появится у объекта.", -134);
        ui.end();
    }
}

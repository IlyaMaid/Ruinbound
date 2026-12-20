package com.aniki.ruinbound;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Rectangle;

/** Coordinates are relative to the center of the safe area, with positive Y upwards. */
final class MenuInput extends InputAdapter {
    enum Action {
        NEW_GAME("Новая игра"), CONTROLS("Управление"), ABOUT("Об игре"), EXIT("Выход"),
        BACK("Назад"), RESUME("Продолжить"), RESTART("Начать заново"),
        RETRY("Повторить"), MAIN_MENU("В главное меню");

        final String label;

        Action(String label) {
            this.label = label;
        }
    }

    final Rectangle[] buttons = {new Rectangle(), new Rectangle(), new Rectangle(), new Rectangle()};
    float scale = 1, centerX, centerY;
    int width, height;
    Action[] actions = {};
    int selected;
    private int pointer = -1;
    private int pressed = -1;
    private Action pending;

    boolean pressed(int index) {
        return pressed == index || pending == actions[index];
    }

    void resize(int width, int height, int left, int right, int top, int bottom) {
        this.width = width;
        this.height = height;
        centerX = (width + left - right) / 2f;
        centerY = (height + top - bottom) / 2f;
        scale = Math.min(Math.max(1, width - left - right) / 560f, Math.max(1, height - top - bottom) / 480f);
        cancel();
    }

    void open(float firstY, Action... actions) {
        cancel();
        this.actions = actions;
        selected = 0;
        for (int i = 0; i < actions.length; i++) {
            buttons[i].set(-139, firstY - 64 * i - 26, 278, 52);
        }
    }

    void cancel() {
        pointer = pressed = -1;
        pending = null;
    }

    Action poll() {
        Action action = pending;
        pending = null;
        return action;
    }

    @Override public boolean keyDown(int key) {
        if (pending != null || pointer >= 0 || actions.length == 0) return false;
        switch (key) {
            case Input.Keys.UP:
            case Input.Keys.W:
                selected = (selected + actions.length - 1) % actions.length;
                break;
            case Input.Keys.DOWN:
            case Input.Keys.S:
                selected = (selected + 1) % actions.length;
                break;
            case Input.Keys.ENTER:
            case Input.Keys.SPACE:
                pending = actions[selected];
                break;
            case Input.Keys.BACK:
            case Input.Keys.ESCAPE:
                if (actions[0] == Action.RESUME) pending = Action.RESUME;
                else if (actions[0] == Action.NEW_GAME) selected = actions.length - 1;
                else pending = actions[actions.length - 1];
                break;
            case Input.Keys.R:
                if (actions[0] == Action.RESUME) pending = Action.RESTART;
                else if (actions[0] == Action.RETRY) pending = Action.RETRY;
                else return false;
                break;
            default: return false;
        }
        return true;
    }

    private int hit(int x, int y) {
        for (int i = 0; i < actions.length; i++) {
            if (buttons[i].contains((x - centerX) / scale, (centerY - y) / scale)) return i;
        }
        return -1;
    }

    @Override public boolean mouseMoved(int x, int y) {
        int index = hit(x, y);
        if (index < 0 || pointer >= 0) return false;
        selected = index;
        return true;
    }

    @Override public boolean touchDown(int x, int y, int id, int button) {
        if (button != Input.Buttons.LEFT || pointer >= 0 || pending != null) return false;
        int index = hit(x, y);
        if (index < 0) return false;
        pointer = id;
        selected = pressed = index;
        return true;
    }

    @Override public boolean touchUp(int x, int y, int id, int button) {
        if (id != pointer || button != Input.Buttons.LEFT) return false;
        if (hit(x, y) == pressed) pending = actions[pressed];
        pointer = pressed = -1;
        return true;
    }

    @Override public boolean touchCancelled(int x, int y, int id, int button) {
        if (id != pointer) return false;
        cancel();
        return true;
    }
}

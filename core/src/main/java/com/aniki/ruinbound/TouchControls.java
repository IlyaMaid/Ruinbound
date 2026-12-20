package com.aniki.ruinbound;

import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;

final class TouchControls implements Disposable {
    private final TouchLayout layout = new TouchLayout();
    private final TouchInputProcessor input = new TouchInputProcessor(layout);
    private final TouchHudRenderer hud;

    TouchControls(AssetLoader assets) {
        hud = new TouchHudRenderer(assets, layout);
    }

    InputProcessor inputProcessor() {
        return input;
    }

    void resize(int width, int height, Viewport game) {
        layout.resize(width, height, game);
        reset();
    }

    FrameCommands read() {
        return input.read();
    }

    void reset() {
        input.reset();
        input.setState(false, false, false);
    }

    void drawRails() {
        hud.drawRails();
    }

    void draw(GameSession game) {
        GameSession.Interaction action = game.interaction();
        input.setState(false, false, action != null);
        hud.draw(game, action, input.movement(), input.attackHeld());
    }

    @Override public void dispose() {
        hud.dispose();
    }
}

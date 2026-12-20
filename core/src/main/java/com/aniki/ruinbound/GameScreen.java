package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.utils.viewport.FitViewport;

import static com.aniki.ruinbound.MenuInput.Action.*;

final class GameScreen extends ScreenAdapter {
    final GameSession session = new GameSession();
    private final Ruinbound app;
    private final DesktopInput desktop = new DesktopInput();
    private final FitViewport viewport = new FitViewport(GameSession.WORLD_WIDTH, GameSession.WORLD_HEIGHT);
    private final GameRenderer renderer;
    private final TouchControls touch;
    private boolean overlay;

    GameScreen(Ruinbound app, AssetLoader assets) {
        this.app = app;
        renderer = new GameRenderer(assets);
        touch = app.android ? new TouchControls(assets) : null;
    }

    @Override public void show() {
        if (app.android) Gdx.input.setCatchKey(Input.Keys.BACK, true);
        bindInput();
    }

    @Override public void hide() {
        if (touch != null) touch.reset();
        Gdx.input.setInputProcessor(null);
    }

    @Override public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
        renderer.setProjection(viewport.getCamera().combined);
        if (touch != null) touch.resize(width, height, viewport);
    }

    void restart() {
        FrameCommands commands = new FrameCommands();
        commands.restart = true;
        session.update(commands, 0);
        if (app.getScreen() == this) bindInput();
    }

    void continueRun() {
        FrameCommands commands = new FrameCommands();
        commands.pause = true;
        session.update(commands, 0);
        bindInput();
    }

    private boolean needsOverlay() {
        return session.paused || session.heroHp == 0 || session.roomCompleted;
    }

    private void bindInput() {
        if (touch != null) touch.reset();
        overlay = needsOverlay();
        if (session.paused) app.openMenu(16, RESUME, RESTART, MAIN_MENU);
        else if (overlay) app.openMenu(-6, RETRY, MAIN_MENU);
        else Gdx.input.setInputProcessor(touch == null ? null : touch.inputProcessor());
    }

    @Override public void render(float delta) {
        if (!needsOverlay()) {
            FrameCommands commands = touch == null ? desktop.read(Gdx.input) : touch.read();
            session.update(commands, delta);
        }
        viewport.apply();
        renderer.draw(session, touch != null, delta);
        if (touch != null) touch.drawRails();

        // Simulation is already stopped. Do not cover the fall or enable invisible menu buttons.
        if (renderer.playingDeath()) {
            if (touch != null && Gdx.input.getInputProcessor() != null) {
                touch.reset();
                Gdx.input.setInputProcessor(null);
            }
            return;
        }
        if (overlay != needsOverlay()) bindInput();
        if (touch != null && !overlay) touch.draw(session);
        if (overlay) app.ui.overlay(session);
    }

    @Override public void pause() {
        if (touch != null && !needsOverlay()) {
            session.paused = true;
            bindInput();
        }
    }

    @Override public void dispose() {
        if (touch != null) touch.dispose();
        renderer.dispose();
    }
}

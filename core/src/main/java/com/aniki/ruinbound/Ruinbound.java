package com.aniki.ruinbound;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class Ruinbound extends Game {
    final MenuInput menu = new MenuInput();
    MenuRenderer ui;
    boolean android;
    private AssetLoader assets;
    private MainMenuScreen mainMenu;
    private ControlsScreen controls;
    private AboutScreen about;
    private GameScreen game;

    @Override public void create() {
        android = Gdx.app.getType() == Application.ApplicationType.Android;
        assets = new AssetLoader();
        ui = new MenuRenderer(assets, menu);
        mainMenu = new MainMenuScreen(this);
        controls = new ControlsScreen(this);
        about = new AboutScreen(this);
        setScreen(mainMenu);
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        menu.resize(width, height, Gdx.graphics.getSafeInsetLeft(), Gdx.graphics.getSafeInsetRight(),
            Gdx.graphics.getSafeInsetTop(), Gdx.graphics.getSafeInsetBottom());
        super.resize(width, height);
    }

    void openMenu(float firstY, MenuInput.Action... actions) {
        menu.open(firstY, actions);
        Gdx.input.setInputProcessor(menu);
        if (android) Gdx.input.setCatchKey(Input.Keys.BACK, screen != mainMenu);
    }

    @Override public void render() {
        super.render();
        // Dispatch after rendering so the destination cannot poll the same frame's input.
        MenuInput.Action action = menu.poll();
        if (action == null) return;
        switch (action) {
            case NEW_GAME:
                if (game == null) game = new GameScreen(this, assets);
                game.restart();
                setScreen(game);
                break;
            case CONTROLS: setScreen(controls); break;
            case ABOUT: setScreen(about); break;
            case BACK:
            case MAIN_MENU: setScreen(mainMenu); break;
            case RESUME: game.continueRun(); break;
            case RESTART:
            case RETRY: game.restart(); break;
            case EXIT: Gdx.app.exit(); break;
        }
    }

    @Override public void pause() {
        menu.cancel();
        super.pause();
    }

    @Override public void dispose() {
        super.dispose();
        Gdx.input.setInputProcessor(null);
        if (android) Gdx.input.setCatchKey(Input.Keys.BACK, false);
        if (game != null) game.dispose();
        ui.dispose();
        assets.dispose();
    }
}

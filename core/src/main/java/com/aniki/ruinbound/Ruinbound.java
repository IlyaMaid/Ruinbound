package com.aniki.ruinbound;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Ruinbound extends ApplicationAdapter {
    private final DesktopInput desktopInput = new DesktopInput();
    private final FitViewport viewport = new FitViewport(GameSession.WORLD_WIDTH, GameSession.WORLD_HEIGHT);
    private GameSession session;
    private AssetLoader assets;
    private GameRenderer renderer;
    private TouchControls touchControls;

    @Override
    public void create() {
        session = new GameSession();
        assets = new AssetLoader();
        renderer = new GameRenderer(assets);
        if (Gdx.app.getType() == Application.ApplicationType.Android) {
            touchControls = new TouchControls(assets);
            Gdx.input.setInputProcessor(touchControls.inputProcessor());
        }
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;

        viewport.update(width, height, true);
        renderer.setProjection(viewport.getCamera().combined);
        if (touchControls != null) {
            touchControls.resize(width, height, viewport);
        }
    }

    @Override
    public void render() {
        FrameCommands commands = touchControls == null ? desktopInput.read(Gdx.input) : touchControls.read();
        session.update(commands, Gdx.graphics.getDeltaTime());
        if (touchControls != null) viewport.apply();
        renderer.draw(session, touchControls != null);
        if (touchControls != null) touchControls.draw(session, renderer);
    }

    @Override
    public void pause() {
        if (touchControls != null) {
            touchControls.reset();
            if (session.heroHp > 0 && !session.roomCompleted) session.paused = true;
        }
    }

    @Override
    public void dispose() {
        if (touchControls != null) {
            Gdx.input.setInputProcessor(null);
            touchControls.dispose();
            touchControls = null;
        }
        if (renderer != null) {
            renderer.dispose();
            renderer = null;
        }
        if (assets != null) {
            assets.dispose();
            assets = null;
        }
    }
}

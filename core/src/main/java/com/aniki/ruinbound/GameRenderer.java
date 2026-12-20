package com.aniki.ruinbound;

import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.ScreenUtils;

final class GameRenderer {
    private final RenderContext context = new RenderContext();
    private final Matrix4 screen = new Matrix4();
    private final WorldRenderer world;
    private final HudRenderer hud;

    GameRenderer(AssetLoader assets) {
        WeaponRenderer weapons = new WeaponRenderer(context.batch, assets);
        world = new WorldRenderer(context, assets, weapons);
        hud = new HudRenderer(context, assets);
    }

    void setProjection(Matrix4 projection) {
        screen.set(projection);
    }

    void draw(GameSession game, boolean mobile, float delta) {
        boolean finished = game.heroHp == 0 || game.roomCompleted;
        ScreenUtils.clear(InterfaceArt.INK);
        world.draw(game, screen, mobile, finished, delta);
        context.setProjection(screen);
        hud.draw(game, mobile, finished);
    }

    boolean playingDeath() {
        return world.playingDeath();
    }

    void dispose() {
        context.dispose();
    }
}

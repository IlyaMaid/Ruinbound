package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.ScreenUtils;

final class GameRenderer {
    private final RenderContext context = new RenderContext();
    private final Matrix4 screen = new Matrix4();
    private final WeaponRenderer weapons;
    private final WorldRenderer world;
    private final HudRenderer hud;

    GameRenderer(AssetLoader assets) {
        weapons = new WeaponRenderer(context.batch, assets);
        world = new WorldRenderer(context, assets, weapons);
        hud = new HudRenderer(context, assets, weapons);
    }

    void setProjection(Matrix4 projection) {
        screen.set(projection);
    }

    void draw(GameSession game, boolean mobile, float delta) {
        boolean finished = game.heroHp == 0 || game.roomCompleted;
        ScreenUtils.clear(0.11f, 0.14f, 0.115f, 1f);
        world.draw(game, screen, mobile, finished, delta);
        context.setProjection(screen);
        hud.draw(game, mobile, finished);
    }

    boolean playingDeath() {
        return world.hero.playingDeath();
    }

    Texture icon(Weapon weapon) {
        return weapons.icon(weapon);
    }

    void dispose() {
        context.dispose();
    }
}

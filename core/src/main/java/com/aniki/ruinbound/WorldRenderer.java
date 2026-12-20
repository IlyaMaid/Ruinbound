package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;

import static com.aniki.ruinbound.GameSession.SQUARE_SIZE;
import static com.aniki.ruinbound.GameSession.WORLD_HEIGHT;
import static com.aniki.ruinbound.GameSession.WORLD_WIDTH;

final class WorldRenderer {
    private final RenderContext context;
    private final Matrix4 world = new Matrix4();
    private final RoomRenderer room;
    private final HeroRenderer hero;
    private final EnemyRenderer enemies;
    private final EffectsRenderer effects;

    WorldRenderer(RenderContext context, AssetLoader assets, WeaponRenderer weapons) {
        this.context = context;
        room = new RoomRenderer(context.batch, assets, weapons);
        hero = new HeroRenderer(context.batch, assets, weapons);
        enemies = new EnemyRenderer(assets);
        effects = new EffectsRenderer(context, assets, weapons);
    }

    private void updateCamera(GameSession game, Matrix4 screen) {
        float scrollX = MathUtils.clamp(game.x + SQUARE_SIZE / 2 - WORLD_WIDTH / 2, 0, game.map.width - WORLD_WIDTH);
        float scrollY = MathUtils.clamp(game.y + SQUARE_SIZE / 2 - WORLD_HEIGHT / 2, 0, game.map.height - WORLD_HEIGHT);
        context.setProjection(world.set(screen).translate(-Math.round(scrollX), -Math.round(scrollY), 0));
    }

    boolean playingDeath() {
        return hero.playingDeath() || enemies.playingFinalDeath();
    }

    void draw(GameSession game, Matrix4 screen, boolean mobile, boolean finished, float delta) {
        enemies.update(game, delta);
        updateCamera(game, screen);
        SpriteBatch batch = context.batch;
        batch.begin();
        room.drawBackground(game);
        batch.end();

        // Cover and loot occlude the sword trail, but stay behind attack warnings.
        if (!finished && game.attackTime > 0f) {
            context.beginShapes();
            effects.drawSwordTrail(game);
            context.endShapes();
        }

        batch.begin();
        room.drawObjects(game);
        batch.end();

        if (!finished) {
            context.beginShapes();
            effects.drawWarnings(game.enemies);
            context.endShapes();
        }

        batch.begin();
        enemies.drawAll(batch);
        hero.draw(game, delta);
        effects.drawProjectiles(game.projectiles, enemies);
        if (!finished) room.drawLootLabels(game, mobile);
        batch.end();
    }
}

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
    private int[] order = new int[0];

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

    private float feet(GameSession game, int index) {
        return index == game.enemies.length ? game.y : enemies.at(index).feetY;
    }

    private void drawActors(GameSession game, float delta) {
        // Sort spawn indices plus the hero, leaving simulation order untouched.
        int n = game.enemies.length;
        if (order.length != n + 1) order = new int[n + 1];
        int count = 0;
        for (int i = 0; i <= n; i++) {
            if (i < n && enemies.at(i) == null) continue;
            int j = count++;
            while (j > 0 && feet(game, order[j - 1]) < feet(game, i)) {
                order[j] = order[j - 1];
                j--;
            }
            order[j] = i;
        }
        for (int i = 0; i < count; i++) {
            int index = order[i];
            room.drawBehind(game, feet(game, index));
            if (index == n) hero.draw(game, delta);
            else enemies.draw(context.batch, enemies.at(index));
        }
        room.drawBehind(game, Float.NEGATIVE_INFINITY);
    }

    void draw(GameSession game, Matrix4 screen, boolean mobile, boolean finished, float delta) {
        hero.prepare(game.weaponSlots[0], game.weaponSlots[1]);
        enemies.update(game, delta);
        room.prepare(game);
        updateCamera(game, screen);
        SpriteBatch batch = context.batch;
        batch.begin();
        room.drawBackground(game);
        batch.end();

        // The sword trail stays on the floor underneath actors and cover.
        if (!finished && game.attackTime > 0f) {
            context.beginShapes();
            effects.drawSwordTrail(game);
            context.endShapes();
        }

        batch.begin();
        room.drawLoot(game);
        batch.end();

        if (!finished) {
            context.beginShapes();
            effects.drawWarnings(game.enemies);
            context.endShapes();
        }

        batch.begin();
        drawActors(game, delta);
        effects.drawProjectiles(game.projectiles, enemies);
        if (!finished) room.drawLootLabels(game, mobile);
        batch.end();
    }
}

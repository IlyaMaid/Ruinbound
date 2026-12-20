package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ObjectFloatMap;

final class EnemyRenderer {
    private final EnemyArt art;
    private ObjectFloatMap<Projectile> nextAges = new ObjectFloatMap<>();
    private ObjectFloatMap<Projectile> shotAges = new ObjectFloatMap<>();
    private Room lastRoom;
    private EnemyAnimation[] animations;
    private boolean finalFall;

    EnemyRenderer(AssetLoader assets) {
        art = new EnemyArt(assets);
    }

    private void enter(GameSession game) {
        art.prepare(game.map);
        animations = new EnemyAnimation[game.enemies.length];
        int knightIndex = 0;
        for (int i = 0; i < animations.length; i++) {
            Enemy enemy = game.enemies[i];
            // Assign once per spawn. Killing a knight cannot change another knight's appearance.
            animations[i] = new EnemyAnimation(art.model(enemy.type, knightIndex), enemy);
            if (enemy.type == EnemyType.KNIGHT) knightIndex++;
        }
        shotAges.clear();
        lastRoom = game.room;
    }

    void update(GameSession game, float delta) {
        if (game.room != lastRoom) enter(game);
        finalFall = false;
        for (int i = 0; i < animations.length; i++) {
            EnemyAnimation animation = animations[i];
            if (animation == null) continue;
            if (!animation.update(game.enemies[i], delta, game.paused)) animations[i] = null;
            else if (game.roomCompleted && animation.dying()) finalFall = true;
        }

        if (game.paused || game.heroHp == 0 || game.roomCompleted) return;
        // Rebuild from live shots in one pass instead of searching the whole list for each old shot.
        for (Projectile shot : game.projectiles) {
            if (shot.owner != ShotOwner.ENEMY) continue;
            float age = shotAges.get(shot, -1);
            nextAges.put(shot, age < 0 ? 0 : age + delta * 1000);
        }
        shotAges.clear();
        ObjectFloatMap<Projectile> empty = shotAges;
        shotAges = nextAges;
        nextAges = empty;
    }

    boolean playingFinalDeath() {
        return finalFall;
    }

    EnemyAnimation at(int spawn) {
        return animations[spawn];
    }

    void draw(SpriteBatch batch, EnemyAnimation animation) {
        art.draw(batch, animation);
    }

    void drawShot(SpriteBatch batch, Projectile shot) {
        art.drawShot(batch, shot, shotAges.get(shot, 0));
    }
}

package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ObjectFloatMap;

final class EnemyRenderer {
    private final EnemyArt art;
    private final ObjectFloatMap<Projectile> shotAges = new ObjectFloatMap<>();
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
        ObjectFloatMap.Entries<Projectile> ages = shotAges.entries();
        while (ages.hasNext()) {
            ObjectFloatMap.Entry<Projectile> age = ages.next();
            if (!game.projectiles.contains(age.key)) ages.remove();
            else shotAges.put(age.key, age.value + delta * 1000);
        }
        for (Projectile shot : game.projectiles) {
            if (shot.owner == ShotOwner.ENEMY && !shotAges.containsKey(shot)) shotAges.put(shot, 0);
        }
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

package com.aniki.ruinbound;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.Iterator;
import java.util.List;

import static com.aniki.ruinbound.GameSession.CROWN_FAN_HALF_COUNT;
import static com.aniki.ruinbound.GameSession.CROWN_FAN_STEP_DEGREES;
import static com.aniki.ruinbound.GameSession.SQUARE_SIZE;

final class ProjectileSystem {
    private static final float ARROW_TIP_OFFSET = 12f;
    private static final float PROJECTILE_HALF_SIZE = 3f;

    private final Vector2 heroGrip = new Vector2();
    private final Rectangle projectileTarget = new Rectangle();

    void releaseHeroArrow(GameSession game, HeroAttack attack) {
        int direction = HeroPose.directionIndex(attack.direction);
        HeroPose.locateGrip(heroGrip, game.x + SQUARE_SIZE / 2f, game.y,
            HeroPose.FRAME_WIDTH, HeroPose.FRAME_HEIGHT, direction, game.heroWalkFrame);
        float centerX = game.x + SQUARE_SIZE / 2f;
        float centerY = game.y + SQUARE_SIZE / 2f;
        float tipX = heroGrip.x + attack.direction.x * ARROW_TIP_OFFSET;
        float tipY = heroGrip.y + attack.direction.y * ARROW_TIP_OFFSET;
        ProjectileArt art = attack.weapon == Weapon.STAFF ? ProjectileArt.MAGIC : ProjectileArt.ARROW;
        int spread = attack.weapon == Weapon.STAFF ? 1 : 0;
        for (int i = -spread; i <= spread && !game.roomCompleted; i++) {
            Vector2 ray = new Vector2(attack.direction).rotateDeg(i * 13);
            Projectile shot = new Projectile(ShotOwner.HERO, art, centerX, centerY, ray.x, ray.y,
                attack.weapon.damage);
            // Sweep from the hero's center to the arrow tip before adding the shot.
            if (advanceProjectile(game, shot, tipX - centerX, tipY - centerY)) game.projectiles.add(shot);
        }
    }

    static void fireEnemy(List<Projectile> projectiles, Enemy e, Vector2 direction) {
        boolean crown = e.type == EnemyType.CROWN;
        Projectile.Volley volley = crown ? new Projectile.Volley() : null;
        int spread = crown ? CROWN_FAN_HALF_COUNT : 0;
        ProjectileArt art = e.type == EnemyType.RUNE_ARCHER ? ProjectileArt.ARROW : ProjectileArt.MAGIC;
        for (int i = -spread; i <= spread; i++) {
            Vector2 ray = new Vector2(direction).rotateDeg(i * CROWN_FAN_STEP_DEGREES);
            Projectile shot = new Projectile(ShotOwner.ENEMY, art, e.cx(), e.cy(), ray.x, ray.y, 1);
            shot.volley = volley;
            projectiles.add(shot);
        }
    }

    void update(GameSession game, float deltaTime) {
        Iterator<Projectile> shots = game.projectiles.iterator();
        while (shots.hasNext() && game.heroHp > 0 && !game.roomCompleted) {
            Projectile shot = shots.next();
            if (shot.owner == ShotOwner.ENEMY && game.room.isGateOpen()) {
                shots.remove();
            } else if (!advanceProjectile(game, shot, shot.velocityX * deltaTime, shot.velocityY * deltaTime)) {
                shots.remove();
            }
        }
    }

    static void removeEnemyShots(List<Projectile> projectiles) {
        projectiles.removeIf(shot -> shot.owner == ShotOwner.ENEMY);
    }

    private boolean advanceProjectile(GameSession game, Projectile shot, float dx, float dy) {
        float obstacleHit = game.collision.firstObstacleHit(game.room, shot.x, shot.y, dx, dy, PROJECTILE_HALF_SIZE);

        float targetHit = Float.POSITIVE_INFINITY;
        Enemy enemyHit = null;
        if (shot.owner == ShotOwner.ENEMY) {
            projectileTarget.set(game.x, game.y, SQUARE_SIZE, SQUARE_SIZE);
            targetHit = RoomCollision.segmentHitFraction(projectileTarget, shot.x, shot.y,
                dx, dy, PROJECTILE_HALF_SIZE);
        } else {
            for (Enemy enemy : game.enemies) {
                if (enemy.hp == 0) continue;
                projectileTarget.set(enemy.x, enemy.y, enemy.size, enemy.size);
                float hit = RoomCollision.segmentHitFraction(projectileTarget, shot.x, shot.y,
                    dx, dy, PROJECTILE_HALF_SIZE);
                if (hit < targetHit) {
                    targetHit = hit;
                    enemyHit = enemy;
                }
            }
        }

        if (targetHit < obstacleHit) {
            if (enemyHit != null) game.damageEnemy(enemyHit, shot.damage);
            else if (shot.volley == null || !shot.volley.hitHero) {
                game.hurtHero(shot.damage);
                if (shot.volley != null) shot.volley.hitHero = true;
            }
            return false;
        }
        if (obstacleHit <= 1f) return false;

        shot.x += dx;
        shot.y += dy;
        return shot.y - PROJECTILE_HALF_SIZE <= game.map.height;
    }
}

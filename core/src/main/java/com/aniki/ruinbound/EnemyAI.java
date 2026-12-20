package com.aniki.ruinbound;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import static com.aniki.ruinbound.GameSession.SQUARE_SIZE;

final class EnemyAI {
    private final Vector2 enemyToHero = new Vector2();
    private final Rectangle heroBounds = new Rectangle();

    void update(GameSession game, float deltaTime) {
        for (Enemy enemy : game.enemies) {
            if (game.heroHp == 0) break;
            if (enemy.hp <= 0) continue;
            float oldX = enemy.x;
            float oldY = enemy.y;
            updateEnemy(game, enemy, deltaTime);
            boolean walking = enemy.attackState == EnemyAttackState.READY
                && (enemy.x != oldX || enemy.y != oldY);
            enemy.walkTime = walking ? enemy.walkTime + deltaTime : 0f;
        }
    }

    private void updateEnemy(GameSession game, Enemy e, float dt) {
        EnemyType type = e.type;
        enemyToHero.set(game.x + SQUARE_SIZE/2 - e.cx(), game.y + SQUARE_SIZE/2 - e.cy());
        float distance = enemyToHero.len();
        boolean visible = !game.blocked(e.cx(), e.cy(), enemyToHero.x, enemyToHero.y);
        if (e.attackState != EnemyAttackState.READY) {
            advanceEnemyAttack(game, e, dt, distance, visible);
            return;
        }
        if (!visible || distance > type.detection) return;
        if (distance > 0) e.facing.set(enemyToHero).nor();
        if (type == EnemyType.MAGE && distance < 140 && !e.alternate) {
            moveEnemy(game, e, -type.speed * dt);
            // Give ground for a limited time, even when backed into a corner.
            e.retreatTime += dt;
            if (e.retreatTime < .45f) return;
            e.retreatTime = 0;
        }
        boolean rush = type == EnemyType.RUNNER && distance > type.attackRange && distance <= 200;
        boolean bossDash = type.boss && !type.ranged && (e.alternate || distance > type.attackRange)
            && distance < 360 && distance > 0;
        if (rush || bossDash) {
            e.attackState = EnemyAttackState.DASH_WARNING;
            e.attackTime = type.preparation;
            e.dashLength = Math.min(rush ? 155 : type == EnemyType.GIANT ? 345 : 290, distance + 36);
            e.dashStartLength = e.dashLength;
            e.alternate = false;
        } else if (distance <= type.attackRange) {
            e.attackState = type.ranged ? EnemyAttackState.RANGED_WINDUP : EnemyAttackState.MELEE_WINDUP;
            e.attackTime = type.preparation;
            if (type == EnemyType.CROWN && e.alternate) {
                e.attackState = EnemyAttackState.FLOOR_WARNING;
                for (int i = 0; i < e.marks.length; i++) {
                    e.marks[i].set(game.x + SQUARE_SIZE/2 + (i-1)*110, game.y + SQUARE_SIZE/2);
                }
            }
            e.alternate = !e.alternate;
        } else {
            moveEnemy(game, e, Math.min(type.speed * dt, distance - type.attackRange));
        }
    }

    private void moveEnemy(GameSession game, Enemy e, float step) {
        e.x = game.collision.moveX(game.room, e.x, e.y, e.facing.x * step, e.size);
        e.y = game.collision.moveY(game.room, e.x, e.y, e.facing.y * step, e.size);
    }

    private void advanceEnemyAttack(GameSession game, Enemy e, float dt, float distance, boolean visible) {
        if (e.attackState == EnemyAttackState.DASH) {
            advanceDash(game, e, dt, visible);
            return;
        }
        if (e.attackState == EnemyAttackState.RANGED_WINDUP && e.type != EnemyType.CROWN
            && visible && distance > 0) {
            e.facing.set(enemyToHero).nor();
        }
        if (e.attackState == EnemyAttackState.RANGED_WINDUP && !visible) {
            recover(e, null);
            return;
        }
        e.attackTime -= dt;
        if (e.attackTime > 0) return;
        switch (e.attackState) {
            case RECOVERY:
                e.resolvedAttack = null;
                e.attackState = EnemyAttackState.READY;
                return;
            case DASH_WARNING:
                e.attackState = EnemyAttackState.DASH;
                return;
            case MELEE_WINDUP:
                if (distance <= e.type.attackRange && visible) CombatSystem.hurtHero(game, e.type.boss ? 2 : 1);
                break;
            case FLOOR_WARNING:
                for (Vector2 mark : e.marks) {
                    if (game.distanceToHeroSquared(mark.x, mark.y) <= Enemy.BLAST_RADIUS * Enemy.BLAST_RADIUS) {
                        CombatSystem.hurtHero(game, 1);
                        break;
                    }
                }
                break;
            case RANGED_WINDUP:
                if (distance > e.type.attackRange) {
                    recover(e, null);
                    return;
                }
                Vector2 direction = e.type == EnemyType.CROWN || enemyToHero.isZero()
                    ? e.facing : enemyToHero.nor();
                ProjectileSystem.fireEnemy(game.projectiles, e, direction);
                break;
            default: break;
        }
        recover(e, e.attackState);
    }

    private void advanceDash(GameSession game, Enemy e, float dt, boolean visible) {
        float step = Math.min(e.dashLength, dt * 500);
        float oldX = e.cx(), oldY = e.cy();
        float wall = game.collision.firstObstacleHit(game.room, oldX, oldY,
            e.facing.x * step, e.facing.y * step, e.size / 2 - .01f);
        moveEnemy(game, e, step * Math.min(1, wall));
        e.dashLength -= step;
        heroBounds.set(game.x, game.y, SQUARE_SIZE, SQUARE_SIZE);
        if (RoomCollision.segmentHitFraction(heroBounds, oldX, oldY,
                e.cx() - oldX, e.cy() - oldY, e.size / 2) <= 1 && visible) {
            CombatSystem.hurtHero(game, 1);
            recover(e, null);
        } else if (wall <= 1 || e.dashLength <= 0) recover(e, null);
    }

    private void recover(Enemy e, EnemyAttackState resolvedAttack) {
        e.resolvedAttack = resolvedAttack;
        e.attackState = EnemyAttackState.RECOVERY;
        e.attackTime = e.type.recovery;
    }
}

package com.aniki.ruinbound;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayDeque;
import java.util.Arrays;

import static com.aniki.ruinbound.Enemy.ENEMY_SIZE;
import static com.aniki.ruinbound.GameSession.ATTACK_DURATION;
import static com.aniki.ruinbound.GameSession.SQUARE_SIZE;

final class CombatSystem {
    private static final float ATTACK_REACH = 52f;
    private static final float ATTACK_HALF_WIDTH = 24f;

    private final ArrayDeque<HeroAttack> queuedAttacks = new ArrayDeque<>();
    private final float[] recoveryLeft = new float[Weapon.values().length];
    private final Vector2 aimDirection = new Vector2();
    private final Polygon enemyHitbox = new Polygon(new float[] {
        0f, 0f, ENEMY_SIZE, 0f, ENEMY_SIZE, ENEMY_SIZE, 0f, ENEMY_SIZE
    });

    static Polygon createAttackArea() {
        return new Polygon(new float[] {
            0f, -ATTACK_HALF_WIDTH, ATTACK_REACH, -ATTACK_HALF_WIDTH,
            ATTACK_REACH, ATTACK_HALF_WIDTH, 0f, ATTACK_HALF_WIDTH
        });
    }

    void resetRecovery() {
        Arrays.fill(recoveryLeft, 0f);
    }

    void updateRecovery(float deltaTime) {
        for (int i = 0; i < recoveryLeft.length; i++) {
            recoveryLeft[i] = Math.max(0f, recoveryLeft[i] - deltaTime);
        }
    }

    void cancelHeroAttacks(GameSession game) {
        queuedAttacks.clear();
        game.heroAttack = null;
        game.heroAttackReleased = false;
        game.heroAttackTime = 0f;
    }

    // Return the attack only on the frame its windup finishes.
    HeroAttack updateHeroAttack(GameSession game, FrameCommands commands, float deltaTime) {
        game.attackTime = Math.max(0f, game.attackTime - deltaTime);
        Weapon weapon = game.weaponSlots[game.activeSlot];
        if (commands.autoAttack && game.heroAttack == null && queuedAttacks.isEmpty()) {
            Vector2 aim = autoAim(game, weapon);
            queuedAttacks.addLast(new HeroAttack(weapon, aim.x, aim.y));
        } else if (weapon.ranged) {
            if (queuedAttacks.isEmpty() && !commands.shotDirection.isZero()) {
                queuedAttacks.addLast(new HeroAttack(weapon, commands.shotDirection.x, commands.shotDirection.y));
            }
        } else if (queuedAttacks.isEmpty() && commands.swingSword) {
            queuedAttacks.addLast(new HeroAttack(weapon, game.facing.x, game.facing.y));
        }
        return advanceHeroAttack(game, deltaTime);
    }

    private Vector2 autoAim(GameSession game, Weapon weapon) {
        float cx = game.x + SQUARE_SIZE/2, cy = game.y + SQUARE_SIZE/2;
        float best = weapon.ranged ? weapon.reach : Float.POSITIVE_INFINITY;
        aimDirection.set(game.facing);
        for (Enemy e : game.enemies) {
            if (e.hp == 0) continue;
            float dx = e.cx() - cx, dy = e.cy() - cy;
            float distance = Vector2.len(dx, dy);
            if (distance == 0 || distance > best || game.blocked(cx, cy, dx, dy)) continue;
            if (!weapon.ranged) {
                float extent = (Math.abs(dx) + Math.abs(dy)) / distance;
                if (distance > weapon.reach + (SQUARE_SIZE+e.size)*extent/2) continue;
            }
            best = distance;
            aimDirection.set(dx, dy).nor();
        }
        return aimDirection;
    }

    private HeroAttack advanceHeroAttack(GameSession game, float deltaTime) {
        if (game.heroAttack != null) {
            game.heroAttackTime += deltaTime;
            if (!game.heroAttackReleased && game.heroAttackTime >= game.heroAttack.windup()) {
                game.heroAttackReleased = true;
                recoveryLeft[game.heroAttack.weapon.ordinal()] = game.heroAttack.recovery();
                game.heroAttackTime = 0f;
                return game.heroAttack;
            }
            if (!game.heroAttackReleased) return null;
        }
        if (recoveryLeft[game.weaponSlots[game.activeSlot].ordinal()] > 0f) {
            return null;
        }
        game.heroAttack = queuedAttacks.pollFirst();
        game.heroAttackReleased = false;
        game.heroAttackTime = 0f;
        return null;
    }

    void swingSword(GameSession game, HeroAttack attack) {
        Weapon sword = attack.weapon;
        Vector2 direction = attack.direction;
        float heroHalfSize = SQUARE_SIZE / 2f;
        float heroCenterX = game.x + heroHalfSize;
        float heroCenterY = game.y + heroHalfSize;
        float frontOffset = heroHalfSize * (Math.abs(direction.x) + Math.abs(direction.y));
        game.attackArea.setScale(sword.reach/ATTACK_REACH, sword.halfWidth/ATTACK_HALF_WIDTH);
        game.attackArea.setPosition(heroCenterX + direction.x * frontOffset, heroCenterY + direction.y * frontOffset);
        game.attackArea.setRotation(direction.angleDeg());
        game.attackTime = ATTACK_DURATION;
        game.heavySwordTrail = sword == Weapon.HEAVY_SWORD;

        Enemy nearest = null;
        float nearestDistance = Float.POSITIVE_INFINITY;
        for (Enemy enemy : game.enemies) {
            if (enemy.hp == 0) continue;
            float toEnemyX = enemy.cx() - heroCenterX;
            float toEnemyY = enemy.cy() - heroCenterY;
            float distance = toEnemyX * toEnemyX + toEnemyY * toEnemyY;
            if (distance >= nearestDistance || game.blocked(heroCenterX, heroCenterY, toEnemyX, toEnemyY)) continue;

            enemyHitbox.setScale(enemy.size/ENEMY_SIZE, enemy.size/ENEMY_SIZE);
            enemyHitbox.setPosition(enemy.x, enemy.y);
            if (Intersector.overlapConvexPolygons(game.attackArea, enemyHitbox)) {
                if (sword == Weapon.CLEAVER) {
                    damageEnemy(game, enemy, sword.damage);
                    continue;
                }
                nearest = enemy;
                nearestDistance = distance;
            }
        }
        if (nearest != null) damageEnemy(game, nearest, sword.damage);
    }

    static void damageEnemy(GameSession game, Enemy enemy, int damage) {
        if (enemy.hp == 0) return;
        enemy.hp = Math.max(0, enemy.hp - damage);
        if (enemy.hp == 0) game.onEnemyDefeated(enemy);
    }

    static void hurtHero(GameSession game, int damage) {
        game.heroHp = Math.max(0, game.heroHp - damage);
    }
}

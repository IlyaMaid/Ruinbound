package com.aniki.ruinbound;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class EnemyAITest {
    private final GameSession game = new GameSession();
    private final EnemyAI ai = new EnemyAI();

    private Enemy spawn(EnemyType type, int x, int y) {
        Enemy enemy = TestEnemies.at(type, x, y);
        game.enemies = new Enemy[]{enemy};
        return enemy;
    }

    @Test
    void guardPursuesVisibleHeroAndStopsAtAttackRange() {
        Enemy guard = spawn(EnemyType.STONE_GUARD, 424, 224);
        ai.update(game, .1f);
        assertEquals(413, guard.x, .001f);
        assertEquals(224, guard.y);
        assertEquals(EnemyAttackState.READY, guard.attackState);
        ai.update(game, 1);
        assertEquals(320 + guard.type.attackRange, guard.cx(), .001f);
    }

    @Test
    void guardIgnoresHeroOutsideDetectionRange() {
        Enemy guard = spawn(EnemyType.STONE_GUARD, 504, 224);
        ai.update(game, 1);
        assertEquals(504, guard.x);
        assertEquals(EnemyAttackState.READY, guard.attackState);
    }

    @Test
    void cratePreventsDetection() {
        game.y = 280;
        Enemy knight = spawn(EnemyType.KNIGHT, 480, 284);
        ai.update(game, 1);
        assertEquals(480, knight.x);
        assertEquals(EnemyAttackState.READY, knight.attackState);
    }

    @Test
    void meleeDamageIsDelayedAndRecoveryPreventsImmediateRepeat() {
        Enemy guard = spawn(EnemyType.STONE_GUARD, 360, 224);
        ai.update(game, 0);
        assertEquals(EnemyAttackState.MELEE_WINDUP, guard.attackState);
        assertEquals(GameSession.HERO_MAX_HP, game.heroHp);
        ai.update(game, guard.type.preparation);
        assertEquals(GameSession.HERO_MAX_HP - 1, game.heroHp);
        assertEquals(EnemyAttackState.RECOVERY, guard.attackState);
        ai.update(game, guard.type.recovery / 2);
        assertEquals(EnemyAttackState.RECOVERY, guard.attackState);
        ai.update(game, guard.type.recovery / 2);
        assertEquals(EnemyAttackState.READY, guard.attackState);
        assertEquals(GameSession.HERO_MAX_HP - 1, game.heroHp);
    }

    @Test
    void leavingMeleeRangeDodgesPendingStrike() {
        Enemy guard = spawn(EnemyType.STONE_GUARD, 360, 224);
        ai.update(game, 0);
        game.x -= 100;
        ai.update(game, guard.type.preparation);
        assertEquals(GameSession.HERO_MAX_HP, game.heroHp);
        assertEquals(EnemyAttackState.RECOVERY, guard.attackState);
    }

    @Test
    void archerTracksMovingHeroDuringWindup() {
        Enemy archer = spawn(EnemyType.RUNE_ARCHER, 204, 224);
        ai.update(game, 0);
        assertEquals(EnemyAttackState.RANGED_WINDUP, archer.attackState);
        assertTrue(game.projectiles.isEmpty());
        game.y += 40;
        ai.update(game, archer.type.preparation);
        assertEquals(1, game.projectiles.size());
        Projectile arrow = game.projectiles.get(0);
        assertEquals(ShotOwner.ENEMY, arrow.owner);
        assertEquals(ProjectileArt.ARROW, arrow.art);
        assertTrue(arrow.velocityX > 0 && arrow.velocityY > 0);
        assertEquals(EnemyAttackState.RECOVERY, archer.attackState);
    }

    @Test
    void archerCancelsShotWhenHeroMovesBehindCover() {
        Enemy archer = spawn(EnemyType.RUNE_ARCHER, 480, 284);
        game.x = 476;
        ai.update(game, 0);
        assertEquals(EnemyAttackState.RANGED_WINDUP, archer.attackState);
        game.x = 364;
        game.y = 280;
        ai.update(game, .1f);
        assertTrue(game.projectiles.isEmpty());
        assertEquals(EnemyAttackState.RECOVERY, archer.attackState);
    }

    @ParameterizedTest
    @EnumSource(value = EnemyType.class, names = {"RUNNER", "GOLEM", "GIANT"})
    void dashWarnsBeforeMovingAndDamagesOnlyOnce(EnemyType type) {
        Enemy enemy = spawn(type, 128, type.boss ? 208 : 224);
        ai.update(game, 0);
        assertEquals(EnemyAttackState.DASH_WARNING, enemy.attackState);
        ai.update(game, type.preparation);
        assertEquals(128, enemy.x);
        assertEquals(EnemyAttackState.DASH, enemy.attackState);
        ai.update(game, .4f);
        assertTrue(enemy.x > 128);
        assertEquals(EnemyAttackState.RECOVERY, enemy.attackState);
        ai.update(game, .05f);
        assertEquals(GameSession.HERO_MAX_HP - 1, game.heroHp);
    }

    @Test
    void crownAlternatesVolleyAndMarkedFloorAttack() {
        Enemy boss = spawn(EnemyType.CROWN, 288, 320);
        ai.update(game, 0);
        ai.update(game, boss.type.preparation);
        assertEquals(5, game.projectiles.size());
        ai.update(game, boss.type.recovery);
        ai.update(game, 0);
        assertEquals(EnemyAttackState.FLOOR_WARNING, boss.attackState);
        ai.update(game, boss.type.preparation);
        assertEquals(GameSession.HERO_MAX_HP - 1, game.heroHp);
        assertEquals(5, game.projectiles.size());
    }

    @Test
    void corneredMageStopsRetreatingAndCasts() {
        game.x = 140;
        Enemy mage = spawn(EnemyType.MAGE, 70, 224);
        ai.update(game, .1f);
        assertEquals(64, mage.x);
        assertEquals(EnemyAttackState.READY, mage.attackState);
        ai.update(game, .4f);
        assertEquals(EnemyAttackState.RANGED_WINDUP, mage.attackState);
        ai.update(game, mage.type.preparation);
        assertEquals(1, game.projectiles.size());
        assertEquals(ProjectileArt.MAGIC, game.projectiles.get(0).art);
    }

    @Test
    void sidesteppedDashStopsAtCrate() {
        game.x = 378;
        game.y = 280;
        Enemy runner = spawn(EnemyType.RUNNER, 300, 284);
        ai.update(game, 0);
        assertTrue(runner.warning());
        game.y -= 100;
        ai.update(game, runner.type.preparation);
        assertEquals(EnemyAttackState.DASH, runner.attackState);
        ai.update(game, .3f);
        assertEquals(418, runner.x + runner.size, .02f);
        assertEquals(EnemyAttackState.RECOVERY, runner.attackState);
        assertFalse(runner.warning());
        assertEquals(GameSession.HERO_MAX_HP, game.heroHp);
    }

    @Test
    void archerDoesNotFireAfterHeroLeavesRange() {
        Enemy archer = spawn(EnemyType.RUNE_ARCHER, 204, 224);
        ai.update(game, 0);
        assertEquals(EnemyAttackState.RANGED_WINDUP, archer.attackState);
        game.x += 80;
        ai.update(game, archer.type.preparation);
        assertEquals(EnemyAttackState.RECOVERY, archer.attackState);
        assertTrue(game.projectiles.isEmpty());
    }
}

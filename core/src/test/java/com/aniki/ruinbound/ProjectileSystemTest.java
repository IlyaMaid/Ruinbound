package com.aniki.ruinbound;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProjectileSystemTest {
    private final ProjectileSystem system = new ProjectileSystem();
    private final GameSession game = new GameSession();

    @Test
    void bowReleasesOneArrowInAimedDirection() {
        system.releaseHeroArrow(game, new HeroAttack(Weapon.REINFORCED_BOW, 1, 0));
        assertEquals(1, game.projectiles.size());
        Projectile arrow = game.projectiles.get(0);
        assertEquals(ShotOwner.HERO, arrow.owner);
        assertEquals(ProjectileArt.ARROW, arrow.art);
        assertEquals(2, arrow.damage);
        assertTrue(arrow.x > game.x + GameSession.SQUARE_SIZE / 2);
        assertTrue(arrow.velocityX > 0);
        assertEquals(0, arrow.velocityY);
    }

    @Test
    void staffFiresThreeDivergingMagicShots() {
        system.releaseHeroArrow(game, new HeroAttack(Weapon.STAFF, 1, 0));
        assertEquals(3, game.projectiles.size());
        for (Projectile shot : game.projectiles) assertEquals(ProjectileArt.MAGIC, shot.art);
        assertTrue(game.projectiles.get(0).velocityY < 0);
        assertEquals(0, game.projectiles.get(1).velocityY);
        assertTrue(game.projectiles.get(2).velocityY > 0);
    }

    @Test
    void fastArrowHitsFirstTargetOnlyAndIsRemoved() {
        Enemy near = TestEnemies.at(EnemyType.KNIGHT, 380, 224);
        Enemy far = TestEnemies.at(EnemyType.KNIGHT, 460, 224);
        game.enemies = new Enemy[]{far, near};
        system.releaseHeroArrow(game, new HeroAttack(Weapon.CROSSBOW, 1, 0));
        system.update(game, .6f);
        assertEquals(1, near.hp);
        assertEquals(far.type.health, far.hp);
        assertTrue(game.projectiles.isEmpty());
    }

    @Test
    void arrowCannotSkipTargetBetweenHeroAndBowTip() {
        Enemy close = TestEnemies.at(EnemyType.KNIGHT, 341, 224);
        game.enemies = new Enemy[]{close};
        system.releaseHeroArrow(game, new HeroAttack(Weapon.BOW, 1, 0));
        assertEquals(close.type.health - 1, close.hp);
        assertTrue(game.projectiles.isEmpty());
    }

    @Test
    void arrowDisappearsAtWall() {
        system.releaseHeroArrow(game, new HeroAttack(Weapon.BOW, 0, -1));
        system.update(game, .1f);
        assertEquals(1, game.projectiles.size());
        system.update(game, .5f);
        assertTrue(game.projectiles.isEmpty());
    }

    @Test
    void crateShieldsTargetEvenAcrossLargeFrame() {
        Enemy enemy = TestEnemies.at(EnemyType.KNIGHT, 480, 284);
        game.enemies = new Enemy[]{enemy};
        game.y = 280;
        system.releaseHeroArrow(game, new HeroAttack(Weapon.BOW, 1, 0));
        system.update(game, .7f);
        assertEquals(enemy.type.health, enemy.hp);
        assertTrue(game.projectiles.isEmpty());
    }

    @Test
    void crownVolleyDamagesHeroOncePerCast() {
        Enemy boss = TestEnemies.at(EnemyType.CROWN, 288, 268);
        for (int cast = 1; cast <= 2; cast++) {
            ProjectileSystem.fireEnemy(game.projectiles, boss, new Vector2(0, -1));
            assertEquals(5, game.projectiles.size());
            system.update(game, .2f);
            assertEquals(GameSession.HERO_MAX_HP - cast, game.heroHp);
            assertTrue(game.projectiles.isEmpty());
        }
    }

    @Test
    void clearingRoomRemovesEnemyShotsButKeepsHeroArrow() {
        Enemy last = TestEnemies.at(EnemyType.RUNNER, 344, 224);
        last.hp = 1;
        game.enemies = new Enemy[]{last};
        ProjectileSystem.fireEnemy(game.projectiles, last, new Vector2(1, 0));
        system.releaseHeroArrow(game, new HeroAttack(Weapon.BOW, -1, 0));
        FrameCommands commands = new FrameCommands();
        commands.swingSword = true;
        game.facing.set(1, 0);
        game.update(commands, 0);
        game.update(new FrameCommands(), Weapon.SWORD.windup);
        assertTrue(game.room.isGateOpen());
        assertEquals(1, game.projectiles.size());
        assertEquals(ShotOwner.HERO, game.projectiles.get(0).owner);
    }

    @Test
    void killingLastEnemyStopsIncomingShotWithinSameFrame() {
        Enemy last = TestEnemies.at(EnemyType.RUNE_ARCHER, 380, 224);
        last.hp = 1;
        game.enemies = new Enemy[]{last};
        system.releaseHeroArrow(game, new HeroAttack(Weapon.BOW, 1, 0));
        ProjectileSystem.fireEnemy(game.projectiles, last, new Vector2(-1, 0));
        assertEquals(2, game.projectiles.size());
        system.update(game, .3f);
        assertTrue(game.room.isGateOpen());
        assertTrue(game.projectiles.isEmpty());
        assertEquals(GameSession.HERO_MAX_HP, game.heroHp);
    }

    @Test
    void lethalEnemyShotPreventsHeroAttackInSameFrame() {
        game.hurtHero(GameSession.HERO_MAX_HP - 1);
        Enemy archer = TestEnemies.at(EnemyType.RUNE_ARCHER, 380, 224);
        game.enemies = new Enemy[]{archer};
        ProjectileSystem.fireEnemy(game.projectiles, archer, new Vector2(-1, 0));
        FrameCommands commands = new FrameCommands();
        commands.autoAttack = true;
        game.update(commands, .3f);
        assertEquals(0, game.heroHp);
        assertNull(game.heroAttack);
        assertTrue(game.projectiles.isEmpty());
    }
}

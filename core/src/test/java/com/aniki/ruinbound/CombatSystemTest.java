package com.aniki.ruinbound;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CombatSystemTest {
    private final GameSession game = new GameSession();
    private final CombatSystem combat = new CombatSystem();
    private final FrameCommands commands = new FrameCommands();
    private Enemy near;
    private Enemy far;

    @BeforeEach
    void lineUpTargets() {
        near = TestEnemies.at(EnemyType.KNIGHT, 344, 224);
        far = TestEnemies.at(EnemyType.KNIGHT, 380, 224);
        game.enemies = new Enemy[]{far, near};
        game.facing.set(1, 0);
    }

    @ParameterizedTest
    @CsvSource({"SWORD, 1", "HEAVY_SWORD, 2", "FOREST_SPEAR, 2", "SABRE, 4"})
    void meleeHitsOnlyNearestTarget(Weapon weapon, int damage) {
        combat.swingSword(game, new HeroAttack(weapon, 1, 0));
        assertEquals(near.type.health - damage, near.hp);
        assertEquals(far.type.health, far.hp);
    }

    @Test
    void cleaverHitsBothTargetsInOneSwing() {
        combat.swingSword(game, new HeroAttack(Weapon.CLEAVER, 1, 0));
        assertEquals(3, near.hp);
        assertEquals(3, far.hp);
    }

    @Test
    void swingDoesNotHitBehindHero() {
        combat.swingSword(game, new HeroAttack(Weapon.CLEAVER, -1, 0));
        assertEquals(near.type.health, near.hp);
        assertEquals(far.type.health, far.hp);
    }

    @Test
    void swordDealsDamageOnlyOnceAfterWindup() {
        commands.swingSword = true;
        game.update(commands, 0);
        commands.swingSword = false;
        game.update(commands, Weapon.SWORD.windup / 2);
        assertEquals(near.type.health, near.hp);
        game.update(commands, Weapon.SWORD.windup / 2);
        game.update(commands, .01f);
        assertEquals(near.type.health - 1, near.hp);
    }

    @Test
    void autoAimPrefersNearestLivingTargetOverFacing() {
        game.facing.set(0, -1);
        far.x = 304;
        far.y = 284;
        commands.autoAttack = true;
        game.update(commands, 0);
        assertTrue(game.heroAttack.direction.epsilonEquals(1, 0, .001f));
    }

    @Test
    void autoAimSkipsDeadAndObstructedTargets() {
        game.activeSlot = 1;
        near.hp = 0;
        game.y = 280;
        Enemy behindCrate = TestEnemies.at(EnemyType.KNIGHT, 470, 284);
        Enemy visible = TestEnemies.at(EnemyType.KNIGHT, 104, 284);
        game.enemies = new Enemy[]{near, behindCrate, visible};
        commands.autoAttack = true;
        game.update(commands, 0);
        assertTrue(game.heroAttack.direction.epsilonEquals(-1, 0, .001f));
    }

    @Test
    void autoAimFallsBackToFacingWhenOutsideMeleeReach() {
        near.x = 470;
        far.x = 510;
        game.facing.set(0, -1);
        commands.autoAttack = true;
        game.update(commands, 0);
        assertTrue(game.heroAttack.direction.epsilonEquals(0, -1, .001f));
    }

    @Test
    void switchingSlotsCancelsPendingMeleeAttack() {
        commands.swingSword = true;
        game.update(commands, 0);
        assertNotNull(game.heroAttack);
        commands.swingSword = false;
        commands.switchSlot = true;
        game.update(commands, Weapon.SWORD.windup);
        assertEquals(1, game.activeSlot);
        assertNull(game.heroAttack);
        assertEquals(near.type.health, near.hp);
    }

    @Test
    void switchingAwayAndBackDoesNotBypassCrossbowRecovery() {
        game.weaponSlots[0] = Weapon.CROSSBOW;
        commands.shotDirection.set(-1, 0);
        game.update(commands, 0);
        commands.shotDirection.setZero();
        game.update(commands, Weapon.CROSSBOW.windup);
        assertEquals(1, game.projectiles.size());

        commands.selectedSlot = 1;
        game.update(commands, 0);
        commands.selectedSlot = 0;
        commands.shotDirection.set(-1, 0);
        game.update(commands, Weapon.CROSSBOW.recovery / 2);
        assertNull(game.heroAttack);
        commands.shotDirection.setZero();
        game.update(commands, Weapon.CROSSBOW.recovery / 2);
        assertEquals(Weapon.CROSSBOW, game.heroAttack.weapon);
        assertFalse(game.heroAttackReleased);
    }
}

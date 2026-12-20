package com.aniki.ruinbound;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameSessionTest {
    private final GameSession game = new GameSession();
    private final FrameCommands commands = new FrameCommands();

    private void clearRoom() {
        for (Enemy enemy : game.enemies) game.damageEnemy(enemy, enemy.hp);
    }

    private void standAtGate() {
        game.x = game.map.exitX - GameSession.SQUARE_SIZE / 2;
        game.y = game.geometry.gate.y - GameSession.SQUARE_SIZE;
    }

    private void enterNextRoom() {
        clearRoom();
        standAtGate();
        FrameCommands exit = new FrameCommands();
        exit.interact = true;
        game.update(exit, 0);
    }

    @Test
    void startsAtFirstSpawnWithFullHealthAndDefaultWeapons() {
        assertEquals(1, game.roomNumber);
        assertEquals(game.map.startX, game.x);
        assertEquals(game.map.startY, game.y);
        assertEquals(GameSession.HERO_MAX_HP, game.heroHp);
        assertArrayEquals(new Weapon[]{Weapon.SWORD, Weapon.BOW}, game.weaponSlots);
        assertEquals(0, game.activeSlot);
        assertFalse(game.paused);
        assertFalse(game.roomCompleted);
    }

    @Test
    void onlyLastDefeatOpensGate() {
        Enemy guard = game.enemies[0];
        game.damageEnemy(guard, guard.hp);
        assertFalse(game.room.isGateOpen());
        assertEquals(1, game.floorWeapons.size());
        game.damageEnemy(guard, 1);
        assertEquals(1, game.floorWeapons.size());
        game.damageEnemy(game.enemies[1], 100);
        assertTrue(game.room.isGateOpen());
        assertFalse(game.roomCompleted);
    }

    @Test
    void cannotExitWhileFighting() {
        standAtGate();
        commands.interact = true;
        commands.movement.set(0, 1);
        game.update(commands, .4f);
        assertEquals(1, game.roomNumber);
        assertFalse(game.nearExit());
        assertEquals(game.geometry.gate.y - GameSession.SQUARE_SIZE, game.y);
    }

    @Test
    void walkingThroughGateLoadsFreshRoom() {
        clearRoom();
        standAtGate();
        assertEquals(GameSession.Interaction.EXIT, game.interaction());
        commands.movement.set(0, 1);
        game.update(commands, .25f);
        assertEquals(2, game.roomNumber);
        assertEquals(game.map.startX, game.x);
        assertEquals(game.map.startY, game.y);
        assertFalse(game.room.isGateOpen());
        assertTrue(game.floorWeapons.isEmpty());
        assertEquals(game.map.spawns.length, game.enemies.length);
    }

    @Test
    void chestRewardAndSelectedSlotPersistThroughExit() {
        clearRoom();
        assertEquals(GameSession.Interaction.OPEN, game.interaction());
        commands.selectedSlot = 1;
        commands.interact = true;
        game.update(commands, 0);
        assertEquals(GameSession.Interaction.SWAP, game.interaction());
        game.update(commands, 0);
        assertEquals(Weapon.REINFORCED_BOW, game.weaponSlots[1]);
        standAtGate();
        game.update(commands, 0);
        assertEquals(2, game.roomNumber);
        assertEquals(1, game.activeSlot);
        assertArrayEquals(new Weapon[]{Weapon.SWORD, Weapon.REINFORCED_BOW}, game.weaponSlots);
    }

    @Test
    void transitionPreservesLostHealth() {
        game.hurtHero(1);
        enterNextRoom();
        assertEquals(2, game.roomNumber);
        assertEquals(GameSession.HERO_MAX_HP - 1, game.heroHp);
    }

    @Test
    void pauseBlocksMovementAndAttacksUntilResume() {
        commands.pause = true;
        game.update(commands, 0);
        commands.pause = false;
        commands.autoAttack = true;
        commands.movement.set(1, 0);
        game.update(commands, .1f);
        assertTrue(game.paused);
        assertEquals(game.map.startX, game.x);
        assertNull(game.heroAttack);
        commands.pause = true;
        game.update(commands, 0);
        commands.pause = false;
        game.update(commands, .1f);
        assertFalse(game.paused);
        assertTrue(game.x > game.map.startX);
        assertNotNull(game.heroAttack);
    }

    @Test
    void deathFreezesRunUntilRestart() {
        enterNextRoom();
        game.weaponSlots[0] = Weapon.SABRE;
        game.hurtHero(100);
        commands.movement.set(1, 0);
        game.update(commands, .2f);
        assertEquals(0, game.heroHp);
        assertEquals(game.map.startX, game.x);
        commands.restart = true;
        game.update(commands, 0);
        assertEquals(1, game.roomNumber);
        assertEquals(GameSession.HERO_MAX_HP, game.heroHp);
        assertEquals(Weapon.SWORD, game.weaponSlots[0]);
        assertFalse(game.room.isGateOpen());
    }

    @Test
    void defeatingFinalBossCompletesCampaignWithoutAnotherExit() {
        for (int room = 1; room < 12; room++) {
            enterNextRoom();
            assertEquals(room + 1, game.roomNumber);
            assertFalse(game.roomCompleted);
        }
        assertEquals(EnemyType.CROWN, game.enemies[0].type);
        clearRoom();
        assertTrue(game.roomCompleted);
        standAtGate();
        commands.interact = true;
        game.update(commands, 0);
        assertEquals(12, game.roomNumber);
        commands.restart = true;
        game.update(commands, 0);
        assertEquals(1, game.roomNumber);
        assertFalse(game.roomCompleted);
    }

    @Test
    void nearerDropTakesPriorityOverChestUntilHeroMovesCloser() {
        clearRoom();
        game.floorWeapons.add(new FloorWeapon(360, 240, Weapon.SABRE));
        game.x = 340;
        assertEquals(GameSession.Interaction.SWAP, game.interaction());
        commands.interact = true;
        game.update(commands, 0);
        assertEquals(Weapon.SABRE, game.weaponSlots[0]);
        assertFalse(game.room.isChestOpen());
        game.x = 300;
        assertEquals(GameSession.Interaction.OPEN, game.interaction());
        game.x = 120;
        assertNull(game.interaction());
    }

    @Test
    void chestRewardUsesOtherSideWhenDropAlreadyOccupiesRightSide() {
        clearRoom();
        game.floorWeapons.add(new FloorWeapon(352, 240, Weapon.SABRE));
        commands.interact = true;
        game.update(commands, 0);
        assertTrue(game.room.isChestOpen());
        FloorWeapon reward = game.floorWeapons.stream()
            .filter(item -> item.weapon == game.map.reward)
            .findFirst().orElseThrow(AssertionError::new);
        assertTrue(reward.x < game.room.chestBounds().x);
    }
}

package com.aniki.ruinbound;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class HeroAnimationTest {
    private static final JsonValue DATA = new JsonReader().parse(new FileHandle("../assets/hero/warden/hero.json"));
    private final GameSession game = new GameSession();
    private final HeroAnimation hero = new HeroAnimation(DATA);

    @Test
    void walkFollowsSessionAcrossAllDirectionsAndStopsOnPause() {
        int[][] axes = {{0, -1}, {-1, 0}, {1, 0}, {0, 1}};
        for (int d = 0; d < axes.length; d++) {
            game.facing.set(axes[d][0], axes[d][1]);
            for (int i = 0; i < 4; i++) {
                game.heroWalkFrame = i;
                hero.update(game, 0);
                assertEquals("walk", hero.action);
                assertEquals(DATA.get("directions").getString(d), hero.frame().getString("dir"));
                assertEquals(i, hero.frame().getInt("frame"));
            }
        }
        game.heroWalkFrame = -1;
        hero.update(game, 0);
        hero.update(game, .27f);
        assertEquals(1, hero.frame().getInt("frame"));
        game.paused = true;
        hero.update(game, .5f);
        assertEquals(1, hero.frame().getInt("frame"));
    }

    @ParameterizedTest
    @EnumSource(Weapon.class)
    void strikeAndReleaseFollowCombatEvenWhenMoving(Weapon weapon) {
        game.weaponSlots[0] = weapon;
        FrameCommands attack = new FrameCommands();
        attack.swingSword = true;
        attack.shotDirection.set(1, 0);
        game.update(attack, 0);
        FrameCommands move = new FrameCommands();
        move.movement.set(-1, 0);
        game.update(move, weapon.windup * .9f);
        hero.update(game, .01f);
        assertFalse(game.heroAttackReleased);
        assertTrue(game.projectiles.isEmpty());
        String melee = weapon == Weapon.CLEAVER || weapon == Weapon.HEAVY_SWORD ? "heavy" : "sword";
        assertEquals(weapon.ranged ? "bow_prepare" : melee, hero.action);
        assertEquals(weapon.ranged ? "right" : "up", hero.frame().getString("dir"));
        assertTrue(game.heroWalkFrame >= 0);
        game.update(move, weapon.windup * .11f);
        hero.update(game, .01f);
        assertTrue(game.heroAttackReleased);
        assertEquals(weapon.ranged ? "bow_release" : melee, hero.action);
        int hit = DATA.get("clips").get(hero.action).get("event").getInt("frame");
        assertEquals(hit, hero.frame().getInt("frame"));
        assertEquals(weapon.ranged ? (weapon == Weapon.STAFF ? 3 : 1) : 0, game.projectiles.size());
        game.update(move, weapon.recovery * .98f);
        hero.update(game, .01f);
        assertEquals(DATA.get("clips").get(hero.action).get("ms").size - 1, hero.frame().getInt("frame"));
    }

    @Test
    void switchingSlotsCancelsDrawAndDoesNotReleaseAnArrow() {
        FrameCommands draw = new FrameCommands();
        draw.selectedSlot = 1;
        draw.shotDirection.set(0, -1);
        game.update(draw, 0);
        hero.update(game, 0);
        assertEquals("bow_prepare", hero.action);
        FrameCommands swap = new FrameCommands();
        swap.switchSlot = true;
        game.update(swap, .15f);
        hero.update(game, .15f);
        assertEquals("idle", hero.action);
        assertEquals(Weapon.SWORD, game.weaponSlots[game.activeSlot]);
        assertTrue(game.projectiles.isEmpty());
    }

    @Test
    void damageEndsAndDeathHoldsUntilRestart() {
        hero.update(game, 0);
        game.hurtHero(1);
        hero.update(game, .016f);
        assertEquals("damage", hero.action);
        hero.update(game, .21f);
        assertEquals("idle", hero.action);
        game.hurtHero(game.heroHp);
        hero.update(game, .016f);
        assertEquals("death", hero.action);
        assertTrue(hero.playingDeath());
        assertTrue(hero.frame().getBoolean("visible"));
        hero.update(game, 2);
        assertFalse(hero.playingDeath());
        assertEquals(5, hero.frame().getInt("frame"));
        assertFalse(hero.frame().getBoolean("visible"));
        FrameCommands restart = new FrameCommands();
        restart.restart = true;
        game.update(restart, 0);
        hero.update(game, 0);
        assertEquals("idle", hero.action);
        assertEquals(0, hero.frame().getInt("frame"));
    }

    @Test
    void damageDuringAnAttackDoesNotHideTheReleaseTick() {
        FrameCommands draw = new FrameCommands();
        draw.selectedSlot = 1;
        draw.shotDirection.set(1, 0);
        game.update(draw, 0);
        hero.update(game, 0);
        game.hurtHero(1);
        game.update(new FrameCommands(), .02f);
        hero.update(game, .02f);
        assertEquals("damage", hero.action);
        game.update(new FrameCommands(), Weapon.BOW.windup);
        hero.update(game, Weapon.BOW.windup);
        assertEquals("bow_release", hero.action);
        assertEquals(0, hero.frame().getInt("frame"));
        assertEquals(1, game.projectiles.size());
    }

    @Test
    void everyOverlayMeetsTheActiveHandInsideItsCell() {
        for (JsonValue clip : DATA.get("clips")) {
            for (JsonValue frame : clip.get("frames")) {
                JsonValue hand = frame.get("hands").get(frame.getString("activeHand"));
                assertEquals(frame.getString("dir").equals("up"), frame.getString("z").equals("behind"));
                for (JsonValue path : clip.get("weapons")) {
                    JsonValue weapon = frame.get("weapon").get(path.name);
                    if (!frame.getBoolean("visible")) {
                        assertNull(weapon);
                        continue;
                    }
                    assertNotNull(weapon);
                    JsonValue bounds = weapon.get("bounds");
                    for (int axis = 0; axis < 2; axis++) {
                        int start = bounds.getInt(axis);
                        assertEquals(hand.getInt(axis), start + weapon.get("gripInBounds").getInt(axis));
                        assertTrue(start >= 0 && start + bounds.getInt(axis + 2) <= frame.get("rect").getInt(axis + 2));
                    }
                }
            }
        }
    }
}

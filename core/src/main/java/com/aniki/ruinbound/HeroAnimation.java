package com.aniki.ruinbound;

import com.badlogic.gdx.utils.JsonValue;

import java.util.HashMap;
import java.util.Map;

/** Presentation clocks only. Attack phases and walking are driven by the session. */
final class HeroAnimation {
    private static final String[] DIRECTIONS = {"down", "left", "right", "up"};

    private static final class Clip {
        final JsonValue[][] frames;
        final int[] ends;
        final int hit;
        final int duration;

        Clip(JsonValue data) {
            ends = data.get("ms").asIntArray();
            for (int i = 1; i < ends.length; i++) ends[i] += ends[i - 1];
            duration = ends[ends.length - 1];
            hit = data.get("event").isNull() ? 0 : data.get("event").getInt("frame");
            frames = new JsonValue[DIRECTIONS.length][ends.length];
            for (JsonValue frame : data.get("frames")) {
                for (int d = 0; d < DIRECTIONS.length; d++) {
                    if (DIRECTIONS[d].equals(frame.getString("dir"))) frames[d][frame.getInt("frame")] = frame;
                }
            }
        }

        int index(float ms) {
            int i = 0;
            while (i + 1 < ends.length && ms >= ends[i]) i++;
            return i;
        }

        int attackIndex(boolean released, float progress) {
            int split = hit == 0 ? 0 : ends[hit - 1];
            int start = released ? split : 0;
            int end = released || split == 0 ? duration : split;
            return index(Math.min(end - 1, start + progress * (end - start)));
        }
    }

    private final Map<String, Clip> clips = new HashMap<>();
    private Room lastRoom;
    private int hp;
    private float elapsed;
    private float damageLeft;
    String action = "idle";
    int direction;
    private int index;

    HeroAnimation(JsonValue data) {
        for (JsonValue clip : data.get("clips")) clips.put(clip.name, new Clip(clip));
    }

    JsonValue frame() {
        return clips.get(action).frames[direction][index];
    }

    boolean playingDeath() {
        return action.equals("death") && elapsed < clips.get("death").duration;
    }

    void update(GameSession game, float delta) {
        // A restart creates a new Room even if the player is still in room one.
        if (lastRoom != game.room) {
            lastRoom = game.room;
            hp = game.heroHp;
            damageLeft = 0;
            action = "idle";
            elapsed = 0;
            index = 0;
            direction = HeroPose.directionIndex(game.facing);
        }
        if (game.paused) return;

        HeroAttack attack = game.heroAttack;
        Clip damage = clips.get("damage");
        damageLeft = game.heroHp < hp ? damage.duration : Math.max(0, damageLeft - delta * 1000);
        hp = game.heroHp;
        if (hp == 0) {
            // GameSession stops updating at death. Finish the fall on the render clock.
            if (!action.equals("death")) {
                direction = HeroPose.directionIndex(attack == null ? game.facing : attack.direction);
            }
            play("death", delta);
            return;
        }

        direction = HeroPose.directionIndex(attack == null ? game.facing : attack.direction);
        // Never hide the combat event itself, even when a hit lands on the hero in the same tick.
        boolean releaseTick = attack != null && game.heroAttackReleased && game.heroAttackTime == 0;
        if (damageLeft > 0 && !releaseTick) {
            action = "damage";
            index = damage.index(damage.duration - damageLeft);
        } else if (attack != null) {
            boolean released = game.heroAttackReleased;
            Weapon weapon = attack.weapon;
            if (weapon.ranged) action = released ? "bow_release" : "bow_prepare";
            else action = weapon == Weapon.HEAVY_SWORD || weapon == Weapon.CLEAVER ? "heavy" : "sword";
            float phase = released ? attack.recovery() : attack.windup();
            index = clips.get(action).attackIndex(released, game.heroAttackTime / phase);
        } else if (game.heroWalkFrame >= 0) {
            action = "walk";
            index = game.heroWalkFrame;
        } else {
            play("idle", game.roomCompleted ? 0 : delta);
        }
    }

    private void play(String next, float delta) {
        Clip clip = clips.get(next);
        elapsed = !next.equals(action) ? 0 : elapsed + delta * 1000;
        if (next.equals("idle")) elapsed %= clip.duration;
        else elapsed = Math.min(elapsed, clip.duration);
        action = next;
        index = clip.index(elapsed);
    }
}

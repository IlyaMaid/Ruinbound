package com.aniki.ruinbound;

import com.badlogic.gdx.utils.JsonValue;

import java.util.HashMap;
import java.util.Map;

/** Presentation clocks only. Attack phases and walking are driven by the session. */
final class HeroAnimation {
    private final Map<String, AnimationClip> clips = new HashMap<>();
    private Room lastRoom;
    private int hp;
    private float elapsed;
    private float damageLeft;
    String action = "idle";
    int direction;
    private int index;

    HeroAnimation(JsonValue data) {
        for (JsonValue clip : data.get("clips")) clips.put(clip.name, new AnimationClip(clip));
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
        AnimationClip damage = clips.get("damage");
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
        AnimationClip clip = clips.get(next);
        elapsed = !next.equals(action) ? 0 : elapsed + delta * 1000;
        if (next.equals("idle")) elapsed %= clip.duration;
        else elapsed = Math.min(elapsed, clip.duration);
        action = next;
        index = clip.index(elapsed);
    }
}

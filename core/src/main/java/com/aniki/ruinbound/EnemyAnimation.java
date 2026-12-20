package com.aniki.ruinbound;

import com.badlogic.gdx.utils.JsonValue;

import java.util.HashMap;
import java.util.Map;

import static com.aniki.ruinbound.EnemyAttackState.*;

/** A presentation instance per spawn. No reference to the actor is kept during its fall. */
final class EnemyAnimation {
    static final class Model {
        final String id;
        final int scale;
        final Map<String, AnimationClip> clips = new HashMap<>();

        Model(JsonValue character) {
            id = character.name;
            scale = character.getInt("scale");
            for (JsonValue clip : character.get("clips")) clips.put(clip.name, new AnimationClip(clip));
        }
    }

    final Model model;
    private int hp;
    private int direction;
    private int index;
    private float elapsed;
    private float damageLeft;
    float cx, feetY;
    String action = "idle";

    EnemyAnimation(Model model, Enemy enemy) {
        this.model = model;
        hp = enemy.type.health;
        locate(enemy);
    }

    private void locate(Enemy enemy) {
        cx = enemy.cx();
        feetY = enemy.y;
        direction = HeroPose.directionIndex(enemy.facing);
    }

    JsonValue frame() {
        return model.clips.get(action).frames[direction][index];
    }

    boolean dying() {
        return hp == 0;
    }

    /** Returns false once the detached last frame has expired. */
    boolean update(Enemy enemy, float delta, boolean paused) {
        if (paused) return true;
        float ms = delta * 1000;
        if (dying()) {
            AnimationClip death = model.clips.get("death");
            elapsed += ms;
            if (elapsed >= death.duration) return false;
            index = death.index(elapsed);
            return true;
        }

        locate(enemy);
        AnimationClip damage = model.clips.get("damage");
        damageLeft = enemy.hp < hp ? damage.duration : Math.max(0, damageLeft - ms);
        hp = enemy.hp;
        if (dying()) {
            action = "death";
            elapsed = 0;
            index = 0;
            return true;
        }

        EnemyAttackState state = enemy.attackState;
        // A cancelled shot enters recovery with no resolved attack. DASH starts at zero distance travelled.
        if (state == DASH) {
            attack(DASH_WARNING, true, 1 - enemy.dashLength / enemy.dashStartLength);
        } else if (enemy.warning()) {
            attack(state, false, 1 - enemy.attackTime / enemy.type.preparation);
            // A hit may interrupt the windup, but keep the final anticipation pose and the event visible.
            if (index == model.clips.get(action).eventFrame - 1) damageLeft = 0;
            else if (damageLeft > 0) showDamage(damage);
        } else if (state == RECOVERY && enemy.resolvedAttack != null && enemy.attackTime == enemy.type.recovery) {
            attack(enemy.resolvedAttack, true, 0);
        } else if (damageLeft > 0) {
            showDamage(damage);
        } else if (state == RECOVERY && enemy.resolvedAttack != null) {
            attack(enemy.resolvedAttack, true, 1 - enemy.attackTime / enemy.type.recovery);
        } else {
            if (enemy.walkTime > 0) {
                action = "walk";
                elapsed = enemy.walkTime * 1000;
            } else {
                elapsed = action.equals("idle") ? elapsed + ms : 0;
                action = "idle";
            }
            AnimationClip loop = model.clips.get(action);
            elapsed %= loop.duration;
            index = loop.index(elapsed);
        }
        return true;
    }

    private void showDamage(AnimationClip damage) {
        action = "damage";
        index = damage.index(damage.duration - damageLeft);
    }

    private void attack(EnemyAttackState state, boolean active, float progress) {
        action = state == DASH_WARNING ? "dash" : state == FLOOR_WARNING ? "marks" : "attack";
        index = model.clips.get(action).attackIndex(active, progress);
    }
}

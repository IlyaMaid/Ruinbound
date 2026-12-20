package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.aniki.ruinbound.GameSession.Enemy;
import com.aniki.ruinbound.GameSession.EnemyAttackState;
import com.aniki.ruinbound.GameSession.EnemyType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static com.aniki.ruinbound.GameSession.EnemyAttackState.*;

final class EnemyRenderer {
    private static final float ACTIVE_DURATION = 0.16f;
    private static final int FEET_PADDING = 4;
    private final List<Texture> textures = new ArrayList<>();
    private final EnumMap<EnemyType, Motion> motions = new EnumMap<>(EnemyType.class);

    private static final class AttackFrames {
        final TextureRegion[][] windup;
        final TextureRegion[][] active;

        AttackFrames(TextureRegion[][] windup, TextureRegion[][] active) {
            this.windup = windup;
            this.active = active;
        }
    }

    private static final class Motion {
        final TextureRegion[] idle;
        final TextureRegion[][] walk;
        final EnumMap<EnemyAttackState, AttackFrames> attacks = new EnumMap<>(EnemyAttackState.class);

        Motion(TextureRegion[] idle, TextureRegion[][] walk) {
            this.idle = idle;
            this.walk = walk;
        }
    }

    EnemyRenderer() {
        addMob(EnemyType.STONE_GUARD, "guardian-idle.png", "guardian");
        addMob(EnemyType.RUNE_ARCHER, "enemies/rune-archer-idle.png", "rune-archer");
        addMob(EnemyType.ZOMBIE, "enemies/zombie-idle.png", "zombie");
        addMob(EnemyType.RUNNER, "enemies/runner-idle.png", "runner");
        addMob(EnemyType.KNIGHT, "enemies/knight-idle.png", "knight");
        addMob(EnemyType.MAGE, "enemies/mage-idle.png", "mage");

        String mobs = "enemies/";
        register(EnemyType.STONE_GUARD, MELEE_WINDUP, mobs + "guardian-melee", "-hit");
        register(EnemyType.RUNE_ARCHER, RANGED_WINDUP, mobs + "rune-archer-shot", "-release");
        register(EnemyType.ZOMBIE, MELEE_WINDUP, mobs + "zombie-melee", "-hit");
        register(EnemyType.RUNNER, MELEE_WINDUP, mobs + "runner-melee", "-hit");
        register(EnemyType.RUNNER, DASH_WARNING, mobs + "runner-dash", "");
        register(EnemyType.KNIGHT, MELEE_WINDUP, mobs + "knight-melee", "-hit");
        register(EnemyType.MAGE, RANGED_WINDUP, mobs + "mage-cast", "-release");

        addBoss(EnemyType.GOLEM);
        addBoss(EnemyType.GIANT);
        addBoss(EnemyType.CROWN);
        register(EnemyType.GOLEM, MELEE_WINDUP, "boss/golem-smash", "-active");
        register(EnemyType.GOLEM, DASH_WARNING, "boss/golem-dash", "-active");
        register(EnemyType.GIANT, MELEE_WINDUP, "boss/giant-sweep", "-active");
        register(EnemyType.GIANT, DASH_WARNING, "boss/giant-dash", "-active");
        register(EnemyType.CROWN, RANGED_WINDUP, "boss/crown-fan", "-active");
        register(EnemyType.CROWN, FLOOR_WARNING, "boss/crown-marks", "-active");
    }

    private void addMob(EnemyType type, String idleFile, String walkName) {
        Texture idle = load(idleFile);
        TextureRegion[] idleFrames = TextureRegion.split(idle, idle.getWidth() / HeroPose.DIRECTION_COUNT,
            idle.getHeight())[0];
        motions.put(type, new Motion(idleFrames, loadFrames("enemies/" + walkName + "-walk", 40)));
    }

    private void addBoss(EnemyType type) {
        TextureRegion idle = new TextureRegion(load("boss/" + type.name() + ".png"));
        motions.put(type, new Motion(new TextureRegion[] {idle}, null));
    }

    private void register(EnemyType type, EnemyAttackState state, String stem, String activeSuffix) {
        int size = type.boss ? 64 : 40;
        motions.get(type).attacks.put(state, new AttackFrames(
            loadFrames(stem + "-windup", size), loadFrames(stem + activeSuffix, size)));
    }

    private TextureRegion[][] loadFrames(String stem, int size) {
        return TextureRegion.split(load(stem + ".png"), size, size);
    }

    private Texture load(String file) {
        Texture texture = new Texture(Gdx.files.internal(file));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textures.add(texture);
        return texture;
    }

    void draw(SpriteBatch batch, Enemy enemy) {
        TextureRegion frame = frame(enemy);
        float size = (enemy.type.boss ? 64 : 40) * RoomTiles.TILE_SCALE;
        batch.draw(frame, enemy.cx() - size / 2f, enemy.y - FEET_PADDING * RoomTiles.TILE_SCALE, size, size);
    }

    TextureRegion frame(Enemy enemy) {
        Motion motion = motions.get(enemy.type);
        int direction = enemy.type.boss ? 0 : HeroPose.directionIndex(enemy.facing);
        AttackFrames windup = motion.attacks.get(enemy.attackState);
        if (windup != null) {
            return timedFrame(windup.windup[direction], 1f - enemy.attackTime / enemy.type.preparation);
        }
        if (enemy.attackState == DASH) {
            AttackFrames dash = motion.attacks.get(DASH_WARNING);
            return timedFrame(dash.active[direction], 1f - enemy.dashLength / enemy.dashStartLength);
        }
        if (enemy.attackState == RECOVERY && enemy.resolvedAttack != null) {
            float elapsed = enemy.type.recovery - enemy.attackTime;
            if (elapsed < ACTIVE_DURATION) {
                AttackFrames attack = motion.attacks.get(enemy.resolvedAttack);
                return timedFrame(attack.active[direction], elapsed / ACTIVE_DURATION);
            }
        }
        if (motion.walk != null && enemy.walkTime > 0f) {
            TextureRegion[] frames = motion.walk[direction];
            float frameDuration = enemy.type == EnemyType.MAGE ? 0.15f : 0.10f;
            return frames[(int) (enemy.walkTime / frameDuration) % frames.length];
        }
        return motion.idle[direction];
    }

    private TextureRegion timedFrame(TextureRegion[] frames, float progress) {
        return frames[MathUtils.clamp((int) (progress * frames.length), 0, frames.length - 1)];
    }

    void dispose() {
        for (Texture texture : textures) texture.dispose();
    }
}

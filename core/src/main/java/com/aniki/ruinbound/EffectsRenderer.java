package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

import static com.aniki.ruinbound.GameSession.ATTACK_DURATION;

final class EffectsRenderer {
    private static final int TRAIL_SEGMENTS = 12;
    private final SpriteBatch batch;
    private final ShapeRenderer shapes;
    private final WeaponRenderer weapons;
    private final Texture magicOrb;

    EffectsRenderer(RenderContext context, AssetLoader assets, WeaponRenderer weapons) {
        batch = context.batch;
        shapes = context.shapes;
        this.weapons = weapons;
        magicOrb = assets.texture("fx/mage-orb.png");
    }

    void drawSwordTrail(GameSession game) {
        float[] corners = game.attackArea.getTransformedVertices();
        boolean heavy = game.heavySwordTrail;
        float opacity = game.attackTime / ATTACK_DURATION;
        shapes.setColor(0.20f, 0.26f, 0.28f, 0.68f * opacity);
        drawTrailBand(corners, 0f, heavy ? 0.33f : 0.21f);
        shapes.setColor(0.88f, 0.96f, 1f, 0.94f * opacity);
        drawTrailBand(corners, 0.025f, heavy ? 0.22f : 0.12f);
    }

    // Build the crescent in the same local coordinates as the hit rectangle.
    private void drawTrailBand(float[] corners, float inset, float thickness) {
        float originX = corners[0];
        float originY = corners[1];
        float forwardX = corners[2] - originX;
        float forwardY = corners[3] - originY;
        float acrossX = corners[6] - originX;
        float acrossY = corners[7] - originY;
        float edgeX = originX + forwardX * 0.30f;
        float edgeY = originY + forwardY * 0.30f;
        float insideX = edgeX;
        float insideY = edgeY;
        for (int step = 1; step <= TRAIL_SEGMENTS; step++) {
            float across = (float) step / TRAIL_SEGMENTS;
            float arch = MathUtils.sin(MathUtils.PI * across);
            float outside = 0.30f + (0.70f - inset) * arch;
            float inside = outside - thickness * arch;
            float baseX = originX + acrossX * across;
            float baseY = originY + acrossY * across;
            float nextEdgeX = baseX + forwardX * outside;
            float nextEdgeY = baseY + forwardY * outside;
            float nextInsideX = baseX + forwardX * inside;
            float nextInsideY = baseY + forwardY * inside;
            shapes.triangle(edgeX, edgeY, nextEdgeX, nextEdgeY, insideX, insideY);
            shapes.triangle(insideX, insideY, nextEdgeX, nextEdgeY, nextInsideX, nextInsideY);
            edgeX = nextEdgeX;
            edgeY = nextEdgeY;
            insideX = nextInsideX;
            insideY = nextInsideY;
        }
    }

    void drawProjectiles(List<Projectile> projectiles) {
        for (Projectile shot : projectiles) {
            if (shot.art == ProjectileArt.MAGIC) {
                float size = 14f;
                batch.draw(magicOrb, shot.x - size / 2f, shot.y - size / 2f, size, size);
            } else {
                float rotation = MathUtils.atan2(shot.velocityY, shot.velocityX) * MathUtils.radDeg;
                if (shot.owner == ShotOwner.ENEMY) batch.setColor(.95f, .60f, 1f, 1f);
                weapons.drawArrow(shot.x, shot.y, rotation);
                batch.setColor(1f, 1f, 1f, 1f);
            }
        }
    }

    void drawWarnings(Enemy[] enemies) {
        for (Enemy enemy : enemies) {
            if (enemy.hp > 0 && enemy.warning()) drawEnemyWarning(enemy);
        }
    }

    private void drawEnemyWarning(Enemy enemy) {
        float center = enemy.cx();
        if (enemy.type == EnemyType.CROWN && enemy.attackState == EnemyAttackState.RANGED_WINDUP) {
            shapes.setColor(.64f, .16f, .98f, .54f);
            for (int ray = -GameSession.CROWN_FAN_HALF_COUNT; ray <= GameSession.CROWN_FAN_HALF_COUNT; ray++) {
                float angle = enemy.facing.angleDeg() + ray * GameSession.CROWN_FAN_STEP_DEGREES;
                shapes.rectLine(center, enemy.cy(), center + MathUtils.cosDeg(angle) * enemy.type.attackRange,
                    enemy.cy() + MathUtils.sinDeg(angle) * enemy.type.attackRange, 5);
            }
        }
        if (enemy.attackState == EnemyAttackState.FLOOR_WARNING) {
            for (Vector2 mark : enemy.marks) {
                shapes.setColor(.60f, .05f, .85f, .55f);
                shapes.circle(mark.x, mark.y, Enemy.BLAST_RADIUS, 40);
                shapes.setColor(1, .7f, 1, .6f);
                shapes.circle(mark.x, mark.y, Enemy.BLAST_RADIUS * (1 - enemy.attackTime / enemy.type.preparation), 40);
            }
            return;
        }
        if (enemy.attackState == EnemyAttackState.DASH_WARNING || enemy.attackState == EnemyAttackState.DASH) {
            shapes.setColor(1, .24f, .04f, .48f);
            shapes.rectLine(center, enemy.cy(), center + enemy.facing.x * enemy.dashLength,
                enemy.cy() + enemy.facing.y * enemy.dashLength, enemy.size);
            return;
        }
        if (enemy.type.boss && !enemy.type.ranged) {
            shapes.setColor(1, .22f, .04f, .48f);
            shapes.circle(center, enemy.cy(), enemy.type.attackRange, 48);
            return;
        }
        shapes.setColor(0.14f, 0.09f, 0.12f, 1f);
        shapes.ellipse(center - 32f, enemy.y - 9f, 64f, 18f);
        if (!enemy.type.ranged) {
            shapes.setColor(1f, 0.53f, 0.12f, 1f);
        } else {
            shapes.setColor(0.72f, 0.40f, 1f, 1f);
        }
        shapes.ellipse(center - 29f, enemy.y - 6f, 58f, 12f);
    }
}

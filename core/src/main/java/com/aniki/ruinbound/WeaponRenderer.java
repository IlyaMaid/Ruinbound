package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

final class WeaponRenderer {
    private static final float SWORD_GRIP_X = 18f;
    private static final float BOW_GRIP_X = 20f;
    private static final float HELD_GRIP_Y = 22f;
    private static final float SWORD_BLADE_ANGLE = 36f;
    private static final int TRAIL_SEGMENTS = 12;
    private static final float[] HELD_ROTATION = {-90f, 0f, 0f, 90f};

    private final SpriteBatch batch;
    private final Texture arrow;

    WeaponRenderer(SpriteBatch batch, AssetLoader assets) {
        this.batch = batch;
        arrow = assets.texture("hero-arrow.png");
    }

    void drawHeld(Texture texture, boolean ranged, boolean heavy, int direction, Vector2 grip,
                  Vector2 attackDirection, float phaseTime, float phaseDuration, boolean released) {
        float width = texture.getWidth() * RoomTiles.TILE_SCALE;
        float height = texture.getHeight() * RoomTiles.TILE_SCALE;
        boolean flip = direction == 1;
        float gripX = ranged ? BOW_GRIP_X : SWORD_GRIP_X;
        float originX = flip ? width - gripX : gripX;
        float rotation = HELD_ROTATION[direction];
        float bowScale = 1f;
        if (attackDirection != null) {
            if (ranged) {
                rotation = attackDirection.angleDeg() - (flip ? 180f : 0f);
                float progress = phaseTime / phaseDuration;
                if (released) {
                    bowScale = 1f - 0.16f * (1f - progress);
                } else {
                    bowScale = 1f + 0.10f * progress;
                    float tipDistance = 6f + 4f * progress;
                    float tipX = grip.x + attackDirection.x * tipDistance;
                    float tipY = grip.y + attackDirection.y * tipDistance;
                    drawArrow(tipX, tipY, attackDirection.angleDeg());
                }
            } else {
                rotation = swordRotation(rotation, flip, attackDirection.angleDeg(),
                    phaseTime / phaseDuration, released, heavy);
            }
        }
        batch.draw(texture, grip.x - originX, grip.y - HELD_GRIP_Y, originX, HELD_GRIP_Y,
            width, height, bowScale, 1f, rotation, 0, 0, texture.getWidth(), texture.getHeight(), flip, false);
    }

    private float swordRotation(float resting, boolean flip, float heading, float progress,
                                boolean released, boolean heavy) {
        float turn = flip ? -1f : 1f;
        float strike = heading - (flip ? 180f - SWORD_BLADE_ANGLE : SWORD_BLADE_ANGLE);
        if (!released) {
            float windup = strike - turn * (heavy ? 72f : 58f);
            return MathUtils.lerpAngleDeg(resting, windup, progress);
        }

        float followThrough = strike + turn * (heavy ? 62f : 46f);
        float followThroughEnd = 0.42f;
        if (progress < followThroughEnd) {
            return MathUtils.lerpAngleDeg(strike, followThrough, progress / followThroughEnd);
        }
        return MathUtils.lerpAngleDeg(followThrough, resting,
            (progress - followThroughEnd) / (1f - followThroughEnd));
    }

    void drawSwordTrail(ShapeRenderer shapes, float[] corners, boolean heavy, float opacity) {
        shapes.setColor(0.20f, 0.26f, 0.28f, 0.68f * opacity);
        drawTrailBand(shapes, corners, 0f, heavy ? 0.33f : 0.21f);
        shapes.setColor(0.88f, 0.96f, 1f, 0.94f * opacity);
        drawTrailBand(shapes, corners, 0.025f, heavy ? 0.22f : 0.12f);
    }

    // Build the crescent in the same local coordinates as the hit rectangle.
    private void drawTrailBand(ShapeRenderer shapes, float[] corners, float inset, float thickness) {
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

    void drawFloor(Texture texture, float centerX, float centerY) {
        float width = texture.getWidth() * RoomTiles.TILE_SCALE;
        float height = texture.getHeight() * RoomTiles.TILE_SCALE;
        batch.draw(texture, centerX - width / 2f, centerY - height / 2f, width, height);
    }

    void drawArrow(float tipX, float tipY, float rotation) {
        float width = arrow.getWidth() * RoomTiles.TILE_SCALE;
        float height = arrow.getHeight() * RoomTiles.TILE_SCALE;
        batch.draw(arrow, tipX - width, tipY - height / 2f, width, height / 2f, width, height,
            1f, 1f, rotation, 0, 0, arrow.getWidth(), arrow.getHeight(), false, false);
    }
}

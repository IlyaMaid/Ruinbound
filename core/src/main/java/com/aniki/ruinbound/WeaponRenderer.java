package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.EnumMap;

final class WeaponRenderer {
    static final int LABEL_WIDTH = 132;
    private static final float SWORD_GRIP_X = 18f;
    private static final float BOW_GRIP_X = 20f;
    private static final float HELD_GRIP_Y = 22f;
    private static final float SWORD_BLADE_ANGLE = 36f;
    private static final float[] HELD_ROTATION = {-90f, 0f, 0f, 90f};

    private static final class WeaponArt {
        final Texture held;
        final Texture floor;
        final Texture slot;

        WeaponArt(Texture held, Texture floor, Texture slot) {
            this.held = held;
            this.floor = floor;
            this.slot = slot;
        }
    }

    private final EnumMap<Weapon, WeaponArt> weaponArt = new EnumMap<>(Weapon.class);
    private final SpriteBatch batch;
    private final Texture arrow;

    WeaponRenderer(SpriteBatch batch, AssetLoader assets) {
        this.batch = batch;
        arrow = assets.texture("hero-arrow.png");
        for (Weapon weapon : Weapon.values()) {
            String name = weapon.spriteName;
            boolean legacy = weapon == Weapon.FOREST_SPEAR || weapon == Weapon.HUNTER_BOW || weapon == Weapon.SABRE;
            weaponArt.put(weapon, new WeaponArt(legacy ? assets.texture(name + "-held.png") : null,
                assets.texture(name + "-floor.png"), assets.texture(name + "-slot.png")));
        }
    }

    Texture icon(Weapon weapon) {
        return weaponArt.get(weapon).slot;
    }

    float floorHalfHeight(Weapon weapon) {
        return weaponArt.get(weapon).floor.getHeight() * RoomTiles.TILE_SCALE / 2f;
    }

    void drawHeld(Weapon weapon, int direction, Vector2 grip,
                  Vector2 attackDirection, float phaseTime, float phaseDuration, boolean released) {
        Texture texture = weaponArt.get(weapon).held;
        boolean ranged = weapon.ranged;
        boolean heavy = weapon == Weapon.HEAVY_SWORD;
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

    void drawFloor(FloorWeapon loot) {
        Texture texture = weaponArt.get(loot.weapon).floor;
        float width = texture.getWidth() * RoomTiles.TILE_SCALE;
        float height = texture.getHeight() * RoomTiles.TILE_SCALE;
        batch.draw(texture, loot.x - width / 2f, loot.y - height / 2f, width, height);
    }

    void drawArrow(float tipX, float tipY, float rotation) {
        float width = arrow.getWidth() * RoomTiles.TILE_SCALE;
        float height = arrow.getHeight() * RoomTiles.TILE_SCALE;
        batch.draw(arrow, tipX - width, tipY - height / 2f, width, height / 2f, width, height,
            1f, 1f, rotation, 0, 0, arrow.getWidth(), arrow.getHeight(), false, false);
    }
}

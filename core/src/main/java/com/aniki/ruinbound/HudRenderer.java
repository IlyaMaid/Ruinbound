package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

final class HudRenderer {
    static final int LABEL_WIDTH = 132;
    static final int LABEL_HEIGHT = 24;
    private static final float HEALTH_BAR_X = 16f;
    private static final float HEALTH_BAR_Y = 7f;
    private static final float HEALTH_BAR_WIDTH = 112f;
    private static final float HEALTH_BAR_HEIGHT = 12f;
    private static final float WEAPON_SLOTS_X = 166f;
    private static final float WEAPON_SLOTS_Y = 4f;
    private static final float HUD_SLOT_HEIGHT = 18f;
    private static final float HUD_SLOT_WITH_ICON_WIDTH = 174f;
    private static final float WEAPON_SLOT_GAP = 4f;

    private final SpriteBatch batch;
    private final ShapeRenderer shapes;
    private final BitmapFont font;

    HudRenderer(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        this.batch = batch;
        this.shapes = shapes;
        this.font = font;
    }

    void drawBackground(int hp, int maxHp, int activeSlot, int slotCount) {
        shapes.setColor(0.34f, 0.37f, 0.43f, 1f);
        shapes.rect(HEALTH_BAR_X, HEALTH_BAR_Y, HEALTH_BAR_WIDTH, HEALTH_BAR_HEIGHT);
        if (hp > 0) {
            float fillWidth = (HEALTH_BAR_WIDTH - 4f) * hp / maxHp;
            shapes.setColor(0.30f, 0.85f, 0.8f, 1f);
            shapes.rect(HEALTH_BAR_X + 2f, HEALTH_BAR_Y + 2f, fillWidth, HEALTH_BAR_HEIGHT - 4f);
        }
        for (int slot = 0; slot < slotCount; slot++) drawSlotBackground(slot, slot == activeSlot);
    }

    void drawHealthText(int hp, int maxHp) {
        font.draw(batch, hp + "/" + maxHp,
            HEALTH_BAR_X + HEALTH_BAR_WIDTH + 8f, HEALTH_BAR_Y + HEALTH_BAR_HEIGHT);
    }

    void drawSlotContent(int slot, Texture icon, GameSession.Weapon weapon) {
        float slotX = weaponSlotX(slot);
        float width = icon.getWidth() * RoomTiles.TILE_SCALE;
        float height = icon.getHeight() * RoomTiles.TILE_SCALE;
        batch.draw(icon, slotX + 4f, WEAPON_SLOTS_Y + (HUD_SLOT_HEIGHT - height) / 2f, width, height);
        float labelX = slotX + HUD_SLOT_WITH_ICON_WIDTH - LABEL_WIDTH;
        font.draw(batch, weapon.title, labelX + 8f, WEAPON_SLOTS_Y + 15f);
    }

    private float weaponSlotX(int slot) {
        return WEAPON_SLOTS_X + slot * (HUD_SLOT_WITH_ICON_WIDTH + WEAPON_SLOT_GAP);
    }

    private void drawSlotBackground(int slot, boolean active) {
        float slotX = weaponSlotX(slot);
        if (active) {
            shapes.setColor(0.34f, 0.26f, 0.14f, 1f);
        } else {
            shapes.setColor(0.20f, 0.22f, 0.27f, 1f);
        }
        shapes.rect(slotX, WEAPON_SLOTS_Y, HUD_SLOT_WITH_ICON_WIDTH, HUD_SLOT_HEIGHT);
        if (active) {
            shapes.setColor(0.95f, 0.73f, 0.34f, 1f);
            shapes.rect(slotX, WEAPON_SLOTS_Y, HUD_SLOT_WITH_ICON_WIDTH, 2f);
        }
    }
}

package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;

import static com.aniki.ruinbound.GameSession.HERO_MAX_HP;
import static com.aniki.ruinbound.GameSession.WORLD_HEIGHT;
import static com.aniki.ruinbound.GameSession.WORLD_WIDTH;
import static com.aniki.ruinbound.WeaponRenderer.LABEL_WIDTH;

final class HudRenderer {
    private static final float HEALTH_BAR_X = 16f;
    private static final float HEALTH_BAR_Y = 7f;
    private static final float HEALTH_BAR_WIDTH = 112f;
    private static final float HEALTH_BAR_HEIGHT = 12f;
    private static final float WEAPON_SLOTS_X = 166f;
    private static final float WEAPON_SLOTS_Y = 4f;
    private static final float HUD_SLOT_HEIGHT = 18f;
    private static final float HUD_SLOT_WITH_ICON_WIDTH = 174f;
    private static final float WEAPON_SLOT_GAP = 4f;

    private final RenderContext context;
    private final WeaponRenderer weapons;
    private final SpriteBatch batch;
    private final ShapeRenderer shapes;
    private final BitmapFont font;

    HudRenderer(RenderContext context, AssetLoader assets, WeaponRenderer weapons) {
        this.context = context;
        this.weapons = weapons;
        batch = context.batch;
        shapes = context.shapes;
        font = assets.hudFont();
    }

    void draw(GameSession game, boolean mobile, boolean finished) {
        Enemy boss = !finished && game.enemies[0].type.boss ? game.enemies[0] : null;
        context.beginShapes();
        if (finished || game.paused) drawPanel();
        if (boss != null) drawBossHealth(boss);
        if (!mobile) drawBackground(game.heroHp, HERO_MAX_HP, game.activeSlot, game.weaponSlots.length);
        context.endShapes();

        batch.begin();
        if (boss != null) {
            font.draw(batch, boss.type.title + "  " + boss.hp + "/" + boss.type.health,
                196, 473, 248, Align.center, false);
        }
        if (!mobile) drawDesktopContent(game, finished);
        batch.end();
    }

    private void drawPanel() {
        shapes.setColor(0.07f, 0.08f, 0.11f, 0.72f);
        shapes.rect(0f, 0f, WORLD_WIDTH, WORLD_HEIGHT);
        shapes.setColor(.88f, .68f, .32f, 1);
        shapes.rect(170, 134, 300, 212);
        shapes.setColor(.06f, .12f, .15f, 1);
        shapes.rect(173, 137, 294, 206);
    }

    private void drawBossHealth(Enemy boss) {
        shapes.setColor(.09f, .06f, .09f, .92f);
        shapes.rect(196, 448, 248, 28);
        shapes.setColor(.78f, .24f, .23f, 1);
        shapes.rect(200, 451, 240f * boss.hp / boss.type.health, 6);
    }

    private void drawDesktopContent(GameSession game, boolean finished) {
        if (game.paused) {
            drawPanelText("Пауза", 264f);
            drawPanelText("Esc · продолжить   /   R · начать заново", 230f);
        }
        drawHealthText(game.heroHp, HERO_MAX_HP);
        font.draw(batch, game.roomNumber + "/" + GameSession.ROOM_COUNT, 534f, 19f);
        for (int slot = 0; slot < game.weaponSlots.length; slot++) {
            drawSlotContent(slot, game.weaponSlots[slot]);
        }
        if (finished) {
            drawPanelText(game.roomCompleted ? "Победа" : "Поражение", 264f);
            drawPanelText("R · начать заново", 230f);
        }
    }

    private void drawPanelText(String text, float y) {
        font.draw(batch, text, 0f, y, WORLD_WIDTH, Align.center, false);
    }

    private void drawBackground(int hp, int maxHp, int activeSlot, int slotCount) {
        shapes.setColor(0.34f, 0.37f, 0.43f, 1f);
        shapes.rect(HEALTH_BAR_X, HEALTH_BAR_Y, HEALTH_BAR_WIDTH, HEALTH_BAR_HEIGHT);
        if (hp > 0) {
            float fillWidth = (HEALTH_BAR_WIDTH - 4f) * hp / maxHp;
            shapes.setColor(0.30f, 0.85f, 0.8f, 1f);
            shapes.rect(HEALTH_BAR_X + 2f, HEALTH_BAR_Y + 2f, fillWidth, HEALTH_BAR_HEIGHT - 4f);
        }
        for (int slot = 0; slot < slotCount; slot++) drawSlotBackground(slot, slot == activeSlot);
    }

    private void drawHealthText(int hp, int maxHp) {
        font.draw(batch, hp + "/" + maxHp,
            HEALTH_BAR_X + HEALTH_BAR_WIDTH + 8f, HEALTH_BAR_Y + HEALTH_BAR_HEIGHT);
    }

    private void drawSlotContent(int slot, Weapon weapon) {
        Texture icon = weapons.icon(weapon);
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

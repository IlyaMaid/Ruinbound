package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import static com.aniki.ruinbound.WeaponRenderer.LABEL_WIDTH;

final class RoomRenderer {
    private static final int LABEL_HEIGHT = 24;
    private final SpriteBatch batch;
    private final WeaponRenderer weapons;
    private final InterfaceArt ui;
    private final RoomTiles roomTiles;
    private int nextProp;
    private Rectangle chestBase;
    private TextureRegion chestSprite;

    RoomRenderer(SpriteBatch batch, AssetLoader assets, WeaponRenderer weapons) {
        this.batch = batch;
        this.weapons = weapons;
        ui = assets.ui();
        roomTiles = new RoomTiles(assets);
    }

    void prepare(GameSession game) {
        roomTiles.prepare(game);
        nextProp = 0;
        chestBase = game.room.chestBounds();
        chestSprite = !game.room.hasChest() ? null : game.room.isChestOpen() ? roomTiles.opened : roomTiles.chest;
    }

    void drawBackground(GameSession game) {
        roomTiles.draw(batch, game.room.isGateOpen());
        if (chestSprite != null) shadow(chestBase.x + chestBase.width / 2, chestBase.y);
        for (Enemy enemy : game.enemies) {
            if (enemy.hp > 0) shadow(enemy.cx(), enemy.y);
        }
        if (game.heroHp > 0) shadow(game.x + GameSession.SQUARE_SIZE / 2, game.y);
    }

    private void shadow(float cx, float y) {
        batch.draw(roomTiles.shadow, Math.round(cx) - 24, Math.round(y) - 6, 48, 16);
    }

    // Consume each object once, from the back wall toward the viewer.
    void drawBehind(GameSession game, float feetY) {
        while (nextProp < roomTiles.props.size()) {
            RoomTiles.Piece prop = roomTiles.props.get(nextProp);
            if (prop.feet < feetY) break;
            if (chestSprite != null && chestBase.y >= prop.feet) drawChest();
            if (occludesActor(prop, game)) {
                batch.setColor(1, 1, 1, .55f);
                prop.draw(batch);
                batch.setColor(1, 1, 1, 1);
            } else prop.draw(batch);
            nextProp++;
        }
        if (chestSprite != null && chestBase.y >= feetY) drawChest();
    }

    private static boolean occludesActor(RoomTiles.Piece prop, GameSession game) {
        float right = prop.left + prop.sprite.getRegionWidth() * RoomTiles.TILE_SCALE;
        float top = prop.bottom + prop.sprite.getRegionHeight() * RoomTiles.TILE_SCALE;
        if (game.y > prop.feet && game.y < top && game.x < right && game.x + GameSession.SQUARE_SIZE > prop.left) {
            return true;
        }
        for (Enemy enemy : game.enemies) {
            if (enemy.hp > 0 && enemy.y > prop.feet && enemy.y < top
                && enemy.x < right && enemy.x + enemy.size > prop.left) return true;
        }
        return false;
    }

    private void drawChest() {
        int width = chestSprite.getRegionWidth() * RoomTiles.TILE_SCALE;
        batch.draw(chestSprite, chestBase.x + (chestBase.width - width) / 2, chestBase.y,
            width, chestSprite.getRegionHeight() * RoomTiles.TILE_SCALE);
        chestSprite = null;
    }

    void drawLoot(GameSession game) {
        for (FloorWeapon loot : game.floorWeapons) weapons.drawFloor(loot);
    }

    void drawLootLabels(GameSession game, boolean mobile) {
        Rectangle chest = game.room.chestBounds();
        float previousLabelX = Float.NEGATIVE_INFINITY;
        float previousLabelY = Float.NEGATIVE_INFINITY;
        for (FloorWeapon loot : game.floorWeapons) {
            float labelX = MathUtils.clamp(loot.x - LABEL_WIDTH / 2f, 0f, game.map.width - LABEL_WIDTH);
            float halfHeight = weapons.floorHalfHeight(loot.weapon);
            // Leave room for the Warden's helmet when standing directly on the pickup.
            float labelY = loot.y + Math.max(halfHeight + 4f, mobile ? 24 : 44);
            if (labelY + 2f * LABEL_HEIGHT > game.geometry.gate.y) {
                labelY = loot.y - halfHeight - 2f * LABEL_HEIGHT;
            }
            float chestTop = chest.y + roomTiles.opened.getRegionHeight() * RoomTiles.TILE_SCALE;
            if (game.room.hasChest() && labelX < chest.x + chest.width && labelX + LABEL_WIDTH > chest.x
                && labelY < chestTop && labelY + 2f * LABEL_HEIGHT > chest.y) {
                labelX = Math.max(labelX, chest.x + chest.width / 2f + roomTiles.opened.getRegionWidth() + 4);
            }
            labelX = Math.min(labelX, game.map.width - LABEL_WIDTH);
            if (Math.abs(labelX - previousLabelX) < LABEL_WIDTH
                && Math.abs(labelY - previousLabelY) < 2f * LABEL_HEIGHT) {
                labelY = Math.min(loot.y - halfHeight - 2f * LABEL_HEIGHT, previousLabelY - 2f * LABEL_HEIGHT);
            }
            drawLootLabel(loot.weapon.title, labelX, labelY + 36f);
            if (!mobile) drawLootLabel("F · обменять", labelX, labelY + 16f);
            previousLabelX = labelX;
            previousLabelY = labelY;
        }

        if (!mobile && game.showOpenChestPrompt()) {
            drawLootLabel("F · открыть", chest.x + (chest.width - LABEL_WIDTH) / 2f,
                chest.y + roomTiles.chest.getRegionHeight() * RoomTiles.TILE_SCALE + 8f);
        }
    }

    private void drawLootLabel(String text, float left, float y) {
        ui.fill(batch, InterfaceArt.INK, .8f, left, y - 15, LABEL_WIDTH, 19);
        ui.label(batch, text, left + LABEL_WIDTH / 2f, y - 5, LABEL_WIDTH - 8, 1.6f, InterfaceArt.TEXT);
    }
}

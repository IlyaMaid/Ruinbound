package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;

import static com.aniki.ruinbound.WeaponRenderer.LABEL_WIDTH;

final class RoomRenderer {
    private static final int LABEL_HEIGHT = 24;
    private final SpriteBatch batch;
    private final WeaponRenderer weapons;
    private final BitmapFont hudFont;
    private final RoomTiles roomTiles;
    private final Texture column;
    private final Texture gateClosedTexture;
    private final Texture gateOpenTexture;
    private final Texture crateTexture;
    private final Texture chestClosedTexture;
    private final Texture chestOpenTexture;

    RoomRenderer(SpriteBatch batch, AssetLoader assets, WeaponRenderer weapons) {
        this.batch = batch;
        this.weapons = weapons;
        hudFont = assets.hudFont();
        column = assets.texture("column.png");
        roomTiles = new RoomTiles(assets);
        gateClosedTexture = assets.texture("gate-closed.png");
        gateOpenTexture = assets.texture("gate-open.png");
        crateTexture = assets.texture("cover-crate.png");
        chestClosedTexture = assets.texture("chest-closed.png");
        chestOpenTexture = assets.texture("chest-open.png");
    }

    void drawBackground(GameSession game) {
        roomTiles.draw(batch, game.geometry, game.map.region);
        drawProp(game.room.isGateOpen() ? gateOpenTexture : gateClosedTexture, game.geometry.gate);
    }

    void drawObjects(GameSession game) {
        for (RoomObstacle cover : game.map.cover) {
            drawProp(cover.kind == RoomObstacle.Kind.COLUMN ? column : crateTexture, cover);
        }
        if (game.room.hasChest()) {
            drawProp(game.room.isChestOpen() ? chestOpenTexture : chestClosedTexture, game.room.chestBounds());
        }
        for (FloorWeapon loot : game.floorWeapons) weapons.drawFloor(loot);
    }

    private void drawProp(Texture texture, Rectangle base) {
        float width = texture.getWidth() * RoomTiles.TILE_SCALE;
        float height = texture.getHeight() * RoomTiles.TILE_SCALE;
        batch.draw(texture, base.x + (base.width - width) / 2f, base.y, width, height);
    }

    void drawLootLabels(GameSession game, boolean mobile) {
        Rectangle chest = game.room.chestBounds();
        float previousLabelX = Float.NEGATIVE_INFINITY;
        float previousLabelY = Float.NEGATIVE_INFINITY;
        for (FloorWeapon loot : game.floorWeapons) {
            float labelX = MathUtils.clamp(loot.x - LABEL_WIDTH / 2f, 0f, game.map.width - LABEL_WIDTH);
            float halfHeight = weapons.floorHalfHeight(loot.weapon);
            float labelY = loot.y + halfHeight + 4f;
            if (labelY + 2f * LABEL_HEIGHT > game.geometry.gate.y) {
                labelY = loot.y - halfHeight - 2f * LABEL_HEIGHT;
            }
            float chestTop = chest.y + chestOpenTexture.getHeight() * RoomTiles.TILE_SCALE;
            if (game.room.hasChest() && labelX < chest.x + chest.width && labelX + LABEL_WIDTH > chest.x
                && labelY < chestTop && labelY + 2f * LABEL_HEIGHT > chest.y) {
                labelX = Math.max(labelX, chest.x + chest.width / 2f);
            }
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
                chest.y + chest.height + 20f);
        }
    }

    private void drawLootLabel(String text, float x, float y) {
        hudFont.setColor(.09f, .07f, .06f, 1f);
        hudFont.draw(batch, text, x, y, LABEL_WIDTH, Align.center, false);
        hudFont.setColor(1f, 1f, 1f, 1f);
    }
}

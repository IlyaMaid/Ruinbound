package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import static com.aniki.ruinbound.InterfaceArt.*;

final class HudRenderer {
    private final SpriteBatch batch;
    private final InterfaceArt ui;

    HudRenderer(RenderContext context, AssetLoader assets) {
        batch = context.batch;
        ui = assets.ui();
    }

    void draw(GameSession game, boolean mobile, boolean finished) {
        if (mobile) return; // Touch HUD uses the safe area of the full display.
        batch.begin();
        if (!finished) ui.boss(batch, game.enemies[0], 320, 476);
        ui.health(batch, 6, 4, 134, 38, game.heroHp);
        for (int i = 0; i < game.weaponSlots.length; i++) {
            Weapon weapon = game.weaponSlots[i];
            boolean active = game.activeSlot == i;
            int x = 144 + 196 * i;
            (active ? ui.selected : ui.slot).draw(batch, x, 4, 192, 38);
            ui.icon(batch, weapon.spriteName, x + 23, 23, 28);
            ui.label(batch, weapon.title, x + 111, 23, 142, 2, active ? MINT : TEXT);
            if (active) ui.fill(batch, MINT, 1, x + 66, 6, 60, 2);
        }
        ui.slot.draw(batch, 536, 4, 98, 38);
        ui.icon(batch, "floor", 554, 23, 23);
        ui.label(batch, game.roomNumber + "/" + GameSession.ROOM_COUNT, 596, 23, 60, 2, GOLD);
        batch.end();
    }
}

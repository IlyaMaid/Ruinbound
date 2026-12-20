package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

import static com.aniki.ruinbound.InterfaceArt.*;

final class TouchHudRenderer implements Disposable {
    private final TouchLayout layout;
    private final RenderContext context = new RenderContext();
    private final SpriteBatch batch = context.batch;
    private final InterfaceArt ui;
    private final Texture scenery;

    TouchHudRenderer(AssetLoader assets, TouchLayout layout) {
        this.layout = layout;
        ui = assets.ui();
        scenery = assets.texture("ui95/terrace.png");
    }

    void drawRails() {
        layout.viewport.apply();
        context.setProjection(layout.viewport.getCamera().combined);
        batch.begin();
        float width = layout.viewport.getWorldWidth();
        rail(0, layout.fieldLeft, false);
        rail(layout.fieldRight, width - layout.fieldRight, true);
        batch.end();
    }

    void draw(GameSession game, GameSession.Interaction action, Vector2 movement, boolean attackHeld) {
        batch.begin();
        Rectangle hp = layout.health, pause = layout.pause;
        float top = hp.y + hp.height;
        float width = Math.max(128, Math.min(hp.width, layout.fieldLeft - hp.x - 6));
        ui.health(batch, hp.x, hp.y, width, hp.height, game.heroHp);
        ui.slot.draw(batch, hp.x, hp.y - 54, width, 51);
        ui.label(batch, game.map.region.title, hp.x + width / 2, hp.y - 17, width - 14, 1.8f, TEXT);
        ui.label(batch, game.roomNumber + "/" + GameSession.ROOM_COUNT, hp.x + width / 2,
            hp.y - 39, width - 14, 2, GOLD);
        float center = layout.viewport.getWorldWidth() / 2;
        // On tablets the two side panels can extend over the playfield.
        float bossX = Math.min(pause.x - 168, Math.max(hp.x + width + 168, center));
        ui.boss(batch, game.enemies[0], bossX, top + 8);
        ui.button.draw(batch, pause.x, pause.y, pause.width, pause.height);
        ui.icon(batch, "pause", pause.x + pause.width / 2, pause.y + pause.height / 2, 26);

        Circle stick = layout.stick, attack = layout.attack;
        ui.icon(batch, "disc", stick.x, stick.y, stick.radius * 2);
        ui.icon(batch, "knob", stick.x + movement.x * stick.radius * .54f,
            stick.y + movement.y * stick.radius * .54f, stick.radius * .84f);
        ui.icon(batch, attackHeld ? "held" : "disc", attack.x, attack.y, attack.radius * 2);
        Weapon current = game.weaponSlots[game.activeSlot];
        ui.icon(batch, current.spriteName, attack.x, attack.y, attack.radius * (attackHeld ? .90f : 1.05f));
        float labelY = Math.max(layout.safeBottom + 13, attack.y - attack.radius - 19);
        ui.label(batch, current.title, attack.x, labelY, Math.min(152, attack.radius * 2.6f), 1.8f, TEXT);

        for (int i = 0; i < layout.slots.length; i++) {
            Rectangle slot = layout.slots[i];
            boolean chosen = i == game.activeSlot;
            (chosen ? ui.active : ui.button).draw(batch, slot.x, slot.y, slot.width, slot.height);
            ui.icon(batch, game.weaponSlots[i].spriteName, slot.x + slot.width / 2, slot.y + slot.height / 2,
                slot.height * .65f);
            if (chosen) ui.icon(batch, "gem", slot.x + slot.width / 2, slot.y + 2, 13);
        }
        if (action != null) interaction(action);
        batch.end();
    }

    private void rail(float x, float width, boolean right) {
        if (width <= 0) return;
        float height = layout.viewport.getWorldHeight();
        float u = Math.min(.5f, width / (height * scenery.getWidth() / scenery.getHeight()));
        batch.draw(scenery, x, 0, width, height, right ? 1 - u : 0, 1, right ? 1 : u, 0);
        ui.fill(batch, INK, .74f, x, 0, width, height);
        ui.fill(batch, GOLD, .65f, right ? x : x + width - 2, 0, 2, height);
    }

    private void interaction(GameSession.Interaction action) {
        Rectangle r = layout.use;
        String icon, text;
        switch (action) {
            case OPEN: icon = "OPEN_CHEST"; text = "Открыть"; break;
            case SWAP: icon = "SWAP"; text = "Обменять"; break;
            default: icon = "gate"; text = "Выход"; break;
        }
        ui.active.draw(batch, r.x, r.y, r.width, r.height);
        ui.icon(batch, icon, r.x + 19, r.y + r.height / 2, 22);
        ui.label(batch, text, r.x + r.width / 2 + 11, r.y + r.height / 2, r.width - 43, 1.8f, TEXT);
    }

    @Override public void dispose() {
        context.dispose();
    }
}

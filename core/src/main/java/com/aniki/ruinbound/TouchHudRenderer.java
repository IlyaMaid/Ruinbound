package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

import java.util.EnumMap;

final class TouchHudRenderer implements Disposable {
    private enum Art {
        ATTACK_BASE, ATTACK_RING, PRESSED_RING, JOYSTICK_BASE, JOYSTICK_KNOB, SLOT_BASE, SLOT_ACTIVE,
        SLOT_INACTIVE, PAUSE, HEART, OPEN_CHEST, SWAP, EXIT, SWORD, BOW, STAFF
    }

    private final TouchLayout layout;
    private final RenderContext context = new RenderContext();
    private final SpriteBatch batch = context.batch;
    private final ShapeRenderer shapes = context.shapes;
    private final BitmapFont font;
    private final EnumMap<Art, Texture> textures = new EnumMap<>(Art.class);

    TouchHudRenderer(AssetLoader assets, TouchLayout layout) {
        this.layout = layout;
        font = assets.hudFont();
        for (Art art : Art.values()) {
            textures.put(art, assets.texture("ui/" + art.name() + ".png"));
        }
    }

    void draw(GameSession game, GameRenderer art, boolean finished, GameSession.Interaction action,
              Vector2 movement, boolean attackHeld) {
        layout.viewport.apply();
        context.setProjection(layout.viewport.getCamera().combined);
        Rectangle health = layout.health;
        Rectangle pause = layout.pause;
        context.beginShapes();
        panel(health, false);
        shapes.setColor(.25f, .84f, .72f, 1);
        shapes.rect(health.x+4, health.y+5, (health.width-8)*game.heroHp/GameSession.HERO_MAX_HP, 18);
        if (!finished) panel(pause, false);
        if (game.paused || finished) panel(layout.restart, true);
        else if (action != null) panel(layout.use, true);
        context.endShapes();

        batch.begin();
        label(game.heroHp+" / "+GameSession.HERO_MAX_HP, health);
        font.draw(batch, game.map.region.title+"  "+game.roomNumber+"/"+GameSession.ROOM_COUNT, health.x, health.y-8);
        batch.draw(textures.get(Art.HEART), health.x+4, health.y+2, 24, 24);
        if (game.paused) label("Играть", pause);
        else if (!finished) batch.draw(textures.get(Art.PAUSE), pause.x+10, pause.y+4, 40, 40);
        if (game.paused || finished) {
            drawOverlay(game);
        } else {
            drawControls(game, art, movement, attackHeld);
            if (action != null) drawInteraction(action);
        }
        batch.end();
    }

    private void drawOverlay(GameSession game) {
        Rectangle restart = layout.restart;
        float width = layout.viewport.getWorldWidth();
        label("Начать заново", restart);
        font.setColor(1, .79f, .40f, 1);
        font.getData().setScale(HudFont.SCALE * 1.6f);
        font.draw(batch, game.paused ? "Пауза" : game.roomCompleted ? "Победа" : "Поражение",
            0, restart.y+157, width, Align.center, false);
        font.getData().setScale(HudFont.SCALE);
        font.setColor(1, 1, 1, 1);
        String summary = game.roomCompleted ? "Пройдено комнат: " + GameSession.ROOM_COUNT
            : game.map.region.title + " · Комната " + game.roomNumber;
        font.draw(batch, summary, 0, restart.y+111, width, Align.center, false);
    }

    private void drawControls(GameSession game, GameRenderer art, Vector2 movement, boolean attackHeld) {
        Circle stick = layout.stick;
        Circle attack = layout.attack;
        disk(stick, Art.JOYSTICK_BASE);
        float knob = stick.radius*.42f;
        batch.draw(textures.get(Art.JOYSTICK_KNOB), stick.x+movement.x*stick.radius*.54f-knob,
            stick.y+movement.y*stick.radius*.54f-knob, knob*2, knob*2);
        disk(attack, Art.ATTACK_BASE);
        disk(attack, attackHeld ? Art.PRESSED_RING : Art.ATTACK_RING);
        for (int i = 0; i < layout.slots.length; i++) {
            Rectangle s = layout.slots[i];
            batch.draw(textures.get(Art.SLOT_BASE), s.x, s.y, s.width, s.height);
            batch.draw(textures.get(game.activeSlot == i ? Art.SLOT_ACTIVE : Art.SLOT_INACTIVE), s.x, s.y, s.width, s.height);
            icon(art.icon(game.weaponSlots[i]), s.x+s.width/2, s.y+s.height/2, s.width*.72f);
        }
        Weapon weapon = game.weaponSlots[game.activeSlot];
        Texture symbol = weapon.labelRow < 2 ? textures.get(weapon.ranged ? Art.BOW : Art.SWORD) : art.icon(weapon);
        if (weapon == Weapon.STAFF) symbol = textures.get(Art.STAFF);
        icon(symbol, attack.x, attack.y, attack.radius*1.25f);
        font.draw(batch, weapon.title, attack.x-80, attack.y-attack.radius-7, 160, Align.center, false);
    }

    private void drawInteraction(GameSession.Interaction action) {
        Rectangle use = layout.use;
        Art symbolId;
        String text;
        switch (action) {
            case OPEN:
                symbolId = Art.OPEN_CHEST;
                text = "Открыть";
                break;
            case SWAP:
                symbolId = Art.SWAP;
                text = "Обменять";
                break;
            default:
                symbolId = Art.EXIT;
                text = "Выход";
                break;
        }
        batch.draw(textures.get(symbolId), use.x+4, use.y+use.height/2-15, 30, 30);
        font.draw(batch, text, use.x+34, use.y+(use.height+font.getCapHeight())/2,
            use.width-36, Align.center, false);
    }

    private void icon(Texture t, float x, float y, float width) {
        float height = width*t.getHeight()/t.getWidth();
        batch.draw(t, x-width/2, y-height/2, width, height);
    }

    private void panel(Rectangle r, boolean active) {
        border(active);
        shapes.rect(r.x, r.y, r.width, r.height);
        shapes.setColor(.06f, .12f, .15f, .95f);
        shapes.rect(r.x+3, r.y+3, r.width-6, r.height-6);
    }

    private void border(boolean active) {
        if (active) shapes.setColor(1, .75f, .3f, 1);
        else shapes.setColor(.36f, .55f, .52f, .8f);
    }

    private void disk(Circle c, Art art) {
        batch.draw(textures.get(art), c.x-c.radius, c.y-c.radius, 2*c.radius, 2*c.radius);
    }

    private void label(String text, Rectangle r) {
        font.draw(batch, text, r.x, r.y+(r.height+font.getCapHeight())/2, r.width, Align.center, false);
    }

    @Override public void dispose() {
        context.dispose();
    }
}

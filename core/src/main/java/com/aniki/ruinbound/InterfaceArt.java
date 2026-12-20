package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;

import java.util.HashMap;
import java.util.Map;

/** One application-wide skin. All drawing helpers restore the shared batch and font colours. */
final class InterfaceArt {
    static final Color INK = Color.valueOf("070e18");
    static final Color GOLD = Color.valueOf("ffda86");
    static final Color MINT = Color.valueOf("74f7dc");
    static final Color TEXT = Color.valueOf("fff1d2");
    static final Color MUTED = Color.valueOf("b7d0cf");
    static final Color RED = Color.valueOf("ee5261");
    private static final Color TEAL = Color.valueOf("20bda8");
    private final Map<String, TextureRegion> icons = new HashMap<>();
    private final BitmapFont font;
    private final GlyphLayout measure = new GlyphLayout();
    final NinePatch panel, button, active, pressed, slot, selected;

    InterfaceArt(AssetLoader assets) {
        font = assets.hudFont();
        TextureAtlas atlas = assets.atlas("ui95/interface.atlas");
        for (TextureAtlas.AtlasRegion region : atlas.getRegions()) icons.put(region.name, region);
        panel = patch("stone", 2);
        button = patch("stone", 1.5f);
        active = patch("focus", 1.5f);
        pressed = patch("pressed", 1.5f);
        slot = patch("stone", 1);
        selected = patch("focus", 1);
    }

    private NinePatch patch(String name, float scale) {
        NinePatch frame = new NinePatch(icons.get(name), 8, 8, 8, 8);
        frame.scale(scale, scale);
        return frame;
    }

    void icon(SpriteBatch batch, String name, float x, float y, float size) {
        TextureRegion sprite = icons.get(name);
        float scale = size / Math.max(sprite.getRegionWidth(), sprite.getRegionHeight());
        float w = Math.round(sprite.getRegionWidth() * scale), h = Math.round(sprite.getRegionHeight() * scale);
        batch.draw(sprite, Math.round(x - w / 2), Math.round(y - h / 2), w, h);
    }

    void fill(SpriteBatch batch, Color color, float alpha, float x, float y, float w, float h) {
        batch.setColor(color.r, color.g, color.b, alpha);
        batch.draw(icons.get("pixel"), x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    void label(SpriteBatch batch, String text, float cx, float cy, float width, float scale, Color color) {
        font.getData().setScale(scale);
        measure.setText(font, text);
        if (measure.width > width) font.getData().setScale(scale * width / measure.width);
        float x = Math.round(cx - width / 2), y = Math.round(cy + font.getCapHeight() / 2);
        font.setColor(INK);
        font.draw(batch, text, x, y - 2, width, Align.center, false);
        font.setColor(color);
        font.draw(batch, text, x, y, width, Align.center, false);
        font.setColor(Color.WHITE);
        font.getData().setScale(HudFont.SCALE);
    }

    void health(SpriteBatch batch, float x, float y, float w, float h, int hp) {
        slot.draw(batch, x, y, w, h);
        icon(batch, "heart_full", x + 17, y + h / 2, 20);
        label(batch, hp + "/" + GameSession.HERO_MAX_HP, x + w - 24, y + h / 2, 36, 2, TEXT);
        float length = w - 78;
        float bottom = y + h / 2 - 5;
        fill(batch, INK, 1, x + 30, bottom - 2, length + 4, 14);
        for (int i = 0; i < GameSession.HERO_MAX_HP; i++) {
            float step = (length + 2) / GameSession.HERO_MAX_HP;
            float left = x + 32 + i * step;
            if (i < hp) {
                fill(batch, TEAL, 1, left, bottom, step - 2, 10);
                fill(batch, MINT, 1, left, bottom + 7, step - 2, 3);
            } else fill(batch, MUTED, .24f, left, bottom, step - 2, 10);
        }
    }

    void boss(SpriteBatch batch, Enemy enemy, float cx, float top) {
        if (!enemy.type.boss || enemy.hp <= 0) return;
        float left = cx - 164;
        slot.draw(batch, left, top - 40, 328, 40);
        icon(batch, "skull", left + 22, top - 20, 26);
        label(batch, enemy.type.title, cx - 14, top - 14, 210, 2, GOLD);
        label(batch, enemy.hp + "/" + enemy.type.health, cx + 122, top - 14, 62, 2, TEXT);
        fill(batch, INK, 1, left + 39, top - 34, 279, 10);
        int length = Math.round(275f * enemy.hp / enemy.type.health);
        fill(batch, RED, 1, left + 41, top - 32, length, 6);
        fill(batch, TEXT, .5f, left + 41, top - 28, length, 2);
    }
}

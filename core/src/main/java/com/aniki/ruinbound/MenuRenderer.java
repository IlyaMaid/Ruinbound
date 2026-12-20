package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;

final class MenuRenderer implements Disposable {
    private static final Color GOLD = Color.valueOf("ffcf76");
    private static final Color MINT = Color.valueOf("7fe3c7");
    private static final Color HINT = Color.valueOf("b0cbc4");
    private static final Color SHADOW = Color.valueOf("070f15");
    private final RenderContext context = new RenderContext();
    private final SpriteBatch batch = context.batch;
    private final ShapeRenderer shapes = context.shapes;
    private final Matrix4 projection = new Matrix4();
    private final MenuInput menu;
    private final BitmapFont font;
    private final Texture floor, cracked, wall, ivy, pillar, sword;

    MenuRenderer(AssetLoader assets, MenuInput menu) {
        this.menu = menu;
        font = assets.hudFont();
        floor = assets.texture("tiles/floor_plain.png");
        cracked = assets.texture("tiles/floor_cracked.png");
        wall = assets.texture("tiles/wall_north_moss.png");
        ivy = assets.texture("forest/ivy-left.png");
        pillar = assets.texture("column.png");
        sword = assets.texture("ui/SWORD.png");
    }

    void begin(boolean overlay) {
        HdpiUtils.glViewport(0, 0, menu.width, menu.height);
        float left = -menu.centerX / menu.scale;
        float bottom = (menu.centerY - menu.height) / menu.scale;
        float width = menu.width / menu.scale;
        float height = menu.height / menu.scale;
        context.setProjection(projection.setToOrtho2D(left, bottom, width, height));
        if (!overlay) backdrop(left, bottom, width, height);
        context.beginShapes();
        if (overlay) {
            shapes.setColor(.025f, .05f, .08f, .74f);
            shapes.rect(left, bottom, width, height);
            panel(-168, -161, 336, 322);
        } else if (menu.actions.length == 1) {
            panel(-266, -225, 532, 450);
        }
        for (int i = 0; i < menu.actions.length; i++) {
            button(menu.buttons[i], i == menu.selected);
        }
        context.endShapes();
        batch.begin();
        for (int i = 0; i < menu.actions.length; i++) {
            Rectangle r = menu.buttons[i];
            text(menu.actions[i].label, r.y + r.height / 2, .88f, i == menu.selected ? GOLD : Color.WHITE);
        }
    }

    private void backdrop(float left, float bottom, float width, float height) {
        ScreenUtils.clear(.05f, .1f, .12f, 1);
        batch.begin();
        batch.setColor(.13f, .22f, .26f, 1);
        for (int y = (int) Math.floor(bottom / 64); y * 64 < bottom + height; y++) {
            for (int x = (int) Math.floor(left / 64); x * 64 < left + width; x++) {
                batch.draw((x + 3 * y) % 7 == 0 ? cracked : floor, x * 64, y * 64, 64, 64);
            }
        }
        batch.setColor(.4f, .56f, .53f, 1);
        for (float x = left; x < left + width; x += 64) {
            batch.draw(wall, x, bottom + height - 52, 64, 64);
            batch.draw(wall, x, bottom - 24, 64, 64);
        }
        for (int side = -1; side <= 1; side += 2) {
            float x = side < 0 ? left : left + width - 80;
            batch.draw(pillar, x, bottom + 22, 80, 120);
            batch.draw(ivy, x + 8, bottom + height - 108, 64, 108);
        }
        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void panel(float x, float y, float w, float h) {
        shapes.setColor(.88f, .68f, .32f, 1);
        shapes.rect(x, y, w, h);
        shapes.setColor(.055f, .11f, .14f, .99f);
        shapes.rect(x + 3, y + 3, w - 6, h - 6);
    }

    private void button(Rectangle r, boolean selected) {
        shapes.setColor(SHADOW);
        shapes.rect(r.x, r.y - 4, r.width, r.height);
        if (selected) shapes.setColor(GOLD);
        else shapes.setColor(.36f, .55f, .52f, 1);
        shapes.rect(r.x, r.y, r.width, r.height);
        if (selected) shapes.setColor(.1f, .26f, .26f, 1);
        else shapes.setColor(.06f, .12f, .15f, 1);
        shapes.rect(r.x + 3, r.y + 3, r.width - 6, r.height - 6);
        if (selected) {
            float y = r.y + r.height / 2;
            shapes.setColor(GOLD);
            shapes.triangle(-121, y - 6, -113, y, -121, y + 6);
            shapes.triangle(121, y - 6, 113, y, 121, y + 6);
        }
    }

    void logo() {
        text("RUINBOUND", 145, 2.64f, SHADOW);
        text("RUINBOUND", 150, 2.64f, GOLD);
        batch.draw(sword, -225, 120, 60, 60);
        batch.draw(sword, 225, 120, -60, 60);
    }

    void heading(String title, float y) {
        text(title, y, 1.48f, GOLD);
    }

    void subheading(String text, float y) {
        text(text, y, .9f, MINT);
    }

    void line(String text, float y) {
        text(text, y, .77f, Color.WHITE);
    }

    void caption(String text, float y) {
        text(text, y, .65f, HINT);
    }

    private void text(String text, float y, float scale, Color color) {
        font.getData().setScale(scale);
        font.setColor(color);
        font.draw(batch, text, -260, y + font.getCapHeight() / 2, 520, Align.center, false);
    }

    void end() {
        batch.end();
        font.getData().setScale(HudFont.SCALE);
        font.setColor(Color.WHITE);
    }

    void overlay(GameSession game) {
        begin(true);
        heading(game.paused ? "Пауза" : game.roomCompleted ? "Победа" : "Поражение", 113);
        caption(game.roomCompleted ? "Пройдено комнат: " + GameSession.ROOM_COUNT
            : game.map.region.title + " · Комната " + game.roomNumber, 75);
        end();
    }

    @Override public void dispose() {
        context.dispose();
    }
}

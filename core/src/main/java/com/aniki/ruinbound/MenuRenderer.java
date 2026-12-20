package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;

import static com.aniki.ruinbound.InterfaceArt.*;

final class MenuRenderer implements Disposable {
    private final RenderContext context = new RenderContext();
    private final SpriteBatch batch = context.batch;
    private final Matrix4 projection = new Matrix4();
    private final MenuInput menu;
    private final InterfaceArt ui;
    private final Texture scenery;
    private final float[] focus;
    private float time;

    MenuRenderer(AssetLoader assets, MenuInput menu) {
        this.menu = menu;
        ui = assets.ui();
        scenery = assets.texture("ui95/terrace.png");
        focus = new float[menu.buttons.length];
    }

    void begin(boolean overlay) {
        float dt = Math.min(.05f, Gdx.graphics.getDeltaTime());
        time = (time + dt) % 120f;
        HdpiUtils.glViewport(0, 0, menu.width, menu.height);
        float left = -menu.centerX / menu.scale;
        float bottom = (menu.centerY - menu.height) / menu.scale;
        float width = menu.width / menu.scale;
        float height = menu.height / menu.scale;
        context.setProjection(projection.setToOrtho2D(left, bottom, width, height));
        if (!overlay) ScreenUtils.clear(.03f, .06f, .08f, 1);
        batch.begin();
        if (overlay) {
            ui.fill(batch, INK, .74f, left, bottom, width, height);
            boolean paused = menu.actions[0] == MenuInput.Action.RESUME;
            float base = paused ? -164 : -128;
            ui.panel.draw(batch, -180, base, 360, 174 - base);
        } else {
            // Keep the two braziers just inside the edges even on a 4:3 display.
            float w = Math.max(width, height * 1.86f);
            float h = Math.max(height, w * scenery.getHeight() / scenery.getWidth());
            batch.draw(scenery, left + (width - w) / 2, bottom + (height - h) / 2, w, h);
            boolean details = menu.actions.length == 1;
            ui.fill(batch, INK, details ? .52f : .16f, left, bottom, width, height);
            if (details) ui.panel.draw(batch, -269, -229, 538, 458);
        }
        for (int i = 0; i < menu.actions.length; i++) {
            float target = i == menu.selected ? 1 : 0;
            focus[i] += (target - focus[i]) * Math.min(1, dt * 14);
            button(i);
        }
    }

    private void button(int i) {
        Rectangle r = menu.buttons[i];
        boolean down = menu.pressed(i);
        boolean chosen = i == menu.selected;
        int grow = down ? -3 : Math.round(focus[i] * 5);
        float y = r.y + (down ? -2 : 0);
        NinePatch frame = down ? ui.pressed : chosen ? ui.active : ui.button;
        ui.fill(batch, INK, .8f, r.x - grow + 6, y - 3, r.width + grow * 2 - 12, 8);
        frame.draw(batch, r.x - grow, y, r.width + grow * 2, r.height);
        float cy = y + r.height / 2;
        ui.icon(batch, symbol(menu.actions[i]), r.x + 30 - grow, cy, down ? 22 : 26);
        ui.label(batch, menu.actions[i].label, 4, cy, r.width - 86, 2, chosen ? MINT : TEXT);
        if (chosen) {
            float pulse = (float)Math.sin(time * Math.PI * 2);
            ui.icon(batch, "gem", r.x + r.width - 23 + grow, cy, down ? 12 : 17 + 3 * pulse);
        }
    }

    private String symbol(MenuInput.Action action) {
        switch (action) {
            case NEW_GAME: return "sword";
            case CONTROLS: return "gear";
            case ABOUT: return "book";
            case RESUME: return "play";
            case BACK: return "back";
            case RESTART:
            case RETRY: return "SWAP";
            default: return "gate";
        }
    }

    private void rule(float y, float halfWidth) {
        ui.fill(batch, GOLD, .8f, -halfWidth, y, halfWidth - 14, 2);
        ui.fill(batch, GOLD, .8f, 14, y, halfWidth - 14, 2);
        ui.icon(batch, "gem", 0, y + 1, 21);
    }

    void logo() {
        ui.icon(batch, "logo", 0, 154, 414);
        rule(104, 120);
    }

    void portrait() {
        ui.icon(batch, "warden", 0, 110, 66);
    }

    void heading(String title, float y) {
        ui.label(batch, title, 0, y, 460, 3, GOLD);
        rule(y - 28, 146);
    }

    void subheading(String text, float y) {
        ui.label(batch, text, 0, y, 480, 2, MINT);
    }

    void line(String text, float y) {
        ui.label(batch, text, 0, y, 496, 2, TEXT);
    }

    void caption(String text, float y) {
        if (menu.actions.length > 1) ui.fill(batch, INK, .84f, -166, y - 13, 332, 26);
        ui.label(batch, text, 0, y, 480, 1.8f, MUTED);
    }

    void end() {
        batch.end();
    }

    void overlay(GameSession game) {
        begin(true);
        boolean won = game.roomCompleted;
        String title = game.paused ? "Пауза" : won ? "Победа" : "Поражение";
        String subtitle = won ? "Пройдено комнат  " + GameSession.ROOM_COUNT + "/" + GameSession.ROOM_COUNT
            : game.map.region.title + "  ·  " + game.roomNumber + "/" + GameSession.ROOM_COUNT;
        ui.icon(batch, game.paused ? "pause" : won ? "crown" : "skull", 0, 166, 42);
        ui.label(batch, title, 0, 118, 300, 3, game.paused ? GOLD : won ? MINT : RED);
        ui.label(batch, subtitle, 0, 79, 314, 2, TEXT);
        if (!game.paused) rule(46, 105);
        end();
    }

    @Override public void dispose() {
        context.dispose();
    }
}

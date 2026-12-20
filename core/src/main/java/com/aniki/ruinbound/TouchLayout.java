package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

final class TouchLayout {
    final ScreenViewport viewport = new ScreenViewport();
    final Circle stick = new Circle();
    final Circle attack = new Circle();
    final Rectangle[] slots = {new Rectangle(), new Rectangle()};
    final Rectangle use = new Rectangle();
    final Rectangle pause = new Rectangle();
    final Rectangle restart = new Rectangle();
    final Rectangle health = new Rectangle();
    float fieldLeft, fieldRight, safeBottom;

    void resize(int width, int height, Viewport game) {
        float scale = 480f / Math.min(width, height);
        viewport.setUnitsPerPixel(scale);
        viewport.update(width, height, true);
        float w = viewport.getWorldWidth(), h = viewport.getWorldHeight();
        float margin = 24 * Gdx.graphics.getDensity();
        float left = Math.max(margin, Gdx.graphics.getSafeInsetLeft()) * scale + 8;
        float right = w - Math.max(margin, Gdx.graphics.getSafeInsetRight()) * scale - 8;
        float top = h - Gdx.graphics.getSafeInsetTop() * scale - 12;
        float bottom = Math.max(50, Math.max(margin, Gdx.graphics.getSafeInsetBottom()) * scale + 8);
        float field = game.getScreenX() * scale;
        fieldLeft = field;
        fieldRight = (game.getScreenX() + game.getScreenWidth()) * scale;
        safeBottom = Gdx.graphics.getSafeInsetBottom() * scale;
        float radius = MathUtils.clamp((field-left)/2, 48, 72);
        stick.set(left + Math.max(radius, (field-left)/2), bottom+radius, radius);
        float unit = MathUtils.clamp((right - w + field)/164f, .78f, 1f);
        float cx = right - Math.max(82*unit, (right-w+field)/2);
        attack.set(cx, bottom + 64*unit, 60*unit);
        for (int i = 0; i < slots.length; i++) {
            slots[i].set(cx + (i*80-76)*unit, bottom+144*unit, 72*unit, 56*unit);
        }
        use.set(cx-62*unit, bottom+212*unit, 124*unit, 52*unit);
        health.set(left, top-28, 144, 28);
        pause.set(right-60, top-48, 60, 48);
        restart.set(w/2-76, h/2-85, 152, 52);
    }
}

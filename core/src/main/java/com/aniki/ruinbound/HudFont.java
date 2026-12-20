package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

final class HudFont {
    static final String FILE = "fonts/ruinbound-hud.fnt";
    static final float SCALE = 0.56f;

    private HudFont() {
    }

    static void configure(BitmapFont font) {
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getData().setScale(SCALE);
    }
}

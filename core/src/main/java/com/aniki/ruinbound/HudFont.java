package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

final class HudFont {
    static final String FILE = "ui95/runes.fnt";
    static final float SCALE = 1.4f;

    private HudFont() {
    }

    static void configure(BitmapFont font) {
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        font.getData().setScale(SCALE);
    }
}

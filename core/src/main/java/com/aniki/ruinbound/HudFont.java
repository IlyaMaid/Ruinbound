package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

final class HudFont {
    static final float SCALE = 0.56f;

    private HudFont() {
    }

    static BitmapFont load() {
        BitmapFont font = new BitmapFont(Gdx.files.internal("fonts/ruinbound-hud.fnt"));
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getData().setScale(SCALE);
        return font;
    }
}

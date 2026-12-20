package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.EnumMap;
import java.util.Locale;

final class RuinsVegetation {
    private static final int SCALE = RoomTiles.TILE_SCALE;
    private static final int TILE = 32 * SCALE;
    private static final int OVERHANG = 8 * SCALE;

    private enum Art {
        CAP_CLEAN, CAP_LIGHT, CAP_DENSE, FLOOR_FISSURE, GRASS_A, GRASS_B,
        IVY_LEFT, IVY_RIGHT, ROOTS_LEFT, ROOTS_RIGHT, SIDE_LEFT, SIDE_RIGHT
    }

    private final EnumMap<Art, Texture> textures = new EnumMap<>(Art.class);

    RuinsVegetation() {
        for (Art art : Art.values()) {
            String name = art.name().toLowerCase(Locale.ROOT).replace('_', '-');
            Texture texture = new Texture(Gdx.files.internal("forest/" + name + ".png"));
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.put(art, texture);
        }
    }

    void drawNorthRun(SpriteBatch batch, float start, float end, float northY, boolean right) {
        float y = northY - OVERHANG;
        for (float x = start; x < end; x += TILE) {
            int section = (int) ((x - start) / TILE);
            float width = Math.min(TILE, end - x);
            boolean nearGate = right ? section == 0 : end - x <= TILE;
            int variation = (section + (right ? 1 : 0)) % 3;
            Art cap = nearGate ? Art.CAP_CLEAN : variation == 0 ? Art.CAP_LIGHT
                : variation == 1 ? Art.CAP_DENSE : Art.CAP_CLEAN;
            batch.draw(textures.get(cap), x, y, width, TILE, 0, 0, (int) (width / SCALE), 32, false, false);
            if (width < TILE || cap == Art.CAP_CLEAN) continue;
            if (cap == Art.CAP_DENSE) draw(batch, right ? Art.IVY_RIGHT : Art.IVY_LEFT, x, y);
            draw(batch, cap == Art.CAP_DENSE ? Art.GRASS_A : Art.GRASS_B, x, y);
        }
    }

    void drawFloorEdges(SpriteBatch batch, float left, float right, float bottom, float top) {
        Texture fissure = textures.get(Art.FLOOR_FISSURE);
        for (float y = top - 2 * TILE; y >= bottom + TILE; y -= 3 * TILE) {
            batch.draw(fissure, left, y, TILE, TILE, 0, 0, 32, 32, false, false);
            if (y - TILE >= bottom + TILE) {
                batch.draw(fissure, right - TILE, y - TILE, TILE, TILE, 0, 0, 32, 32, true, false);
            }
        }
    }

    void drawWallEdges(SpriteBatch batch, float left, float right, float northY, float sideBottom) {
        draw(batch, Art.ROOTS_LEFT, left, northY - OVERHANG);
        draw(batch, Art.ROOTS_RIGHT, right - TILE, northY - OVERHANG);
        for (float y = sideBottom + OVERHANG; y + TILE < northY - TILE; y += 2 * TILE) {
            draw(batch, Art.SIDE_LEFT, left, y);
            draw(batch, Art.SIDE_RIGHT, right - TILE, y + OVERHANG * 2f);
        }
    }

    private void draw(SpriteBatch batch, Art art, float x, float y) {
        batch.draw(textures.get(art), x, y, TILE, TILE);
    }

    void dispose() {
        for (Texture texture : textures.values()) texture.dispose();
    }
}

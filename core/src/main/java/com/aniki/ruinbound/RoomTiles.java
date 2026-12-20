package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

import static com.aniki.ruinbound.RoomDefinition.Region.*;

/** Static drawing commands built once on room entry, in world coordinates. */
final class RoomTiles {
    static final int TILE_SCALE = 2;
    static final int TILE = 32 * TILE_SCALE;
    private static final String ROOT = "rooms94/";

    static final class Piece {
        final TextureRegion sprite;
        final float left, bottom, feet;

        Piece(TextureRegion sprite, float left, float bottom) {
            this(sprite, left, bottom, bottom);
        }

        Piece(TextureRegion sprite, float left, float bottom, float feet) {
            this.sprite = sprite;
            this.left = left;
            this.bottom = bottom;
            this.feet = feet;
        }

        void draw(SpriteBatch batch) {
            batch.draw(sprite, left, bottom, sprite.getRegionWidth() * TILE_SCALE, sprite.getRegionHeight() * TILE_SCALE);
        }
    }

    private final AssetLoader assets;
    private final TextureAtlas common;
    private TextureAtlas local;
    private String path;
    private Room lastRoom;
    private final List<Piece> ground = new ArrayList<>();
    private final List<Piece> bases = new ArrayList<>();
    private final List<Piece> architecture = new ArrayList<>();
    final List<Piece> props = new ArrayList<>();
    private Piece closed, open;
    final TextureRegion chest, opened, shadow;
    int width, height;

    RoomTiles(AssetLoader assets) {
        this.assets = assets;
        common = assets.atlas(ROOT + "common.atlas");
        chest = common.findRegion("chest");
        opened = common.findRegion("opened");
        shadow = common.findRegion("shadow");
    }

    void prepare(GameSession game) {
        if (game.room == lastRoom) return;
        RoomDefinition map = game.map;
        RoomGeometry geometry = game.geometry;
        ground.clear();
        bases.clear();
        architecture.clear();
        props.clear();
        String next = ROOT + (map.region == RUINS ? "forest" : map.region == CRYPT ? "crypt" : "castle") + ".atlas";
        if (!next.equals(path)) {
            if (path != null) assets.unloadAtlas(path);
            local = assets.atlas(next);
            path = next;
        }
        width = map.width;
        height = map.height;
        floor(map, geometry);
        walls(map, geometry);
        RoomDecorations.arrange(this, map);
        int column = 0;
        for (RoomObstacle base : map.cover) {
            String name = base.kind == RoomObstacle.Kind.CRATE ? "crate"
                : map.region == RUINS ? "broken" + column++ % 2 : "pillar";
            int cx = (int)(base.x + base.width / 2);
            floorDetail("shadow", cx, (int)base.y - 6);
            TextureRegion sprite = region(name);
            int w = sprite.getRegionWidth();
            int lower = (int)base.height / TILE_SCALE;
            int upper = sprite.getRegionHeight() - lower;
            bases.add(new Piece(new TextureRegion(sprite, 0, upper, w, lower), cx - w, base.y));
            props.add(new Piece(new TextureRegion(sprite, 0, 0, w, upper), cx - w,
                base.y + base.height, base.y));
        }
        props.sort((a, b) -> Float.compare(b.feet, a.feet));
        lastRoom = game.room;
    }

    private TextureRegion region(String name) {
        TextureRegion sprite = local.findRegion(name);
        if (sprite == null) sprite = common.findRegion(name);
        if (sprite == null) throw new IllegalArgumentException("Unknown room sprite " + name);
        return sprite;
    }

    private Piece centered(String name, int cx, int y, boolean mirror) {
        TextureRegion sprite = region(name);
        if (mirror) {
            sprite = new TextureRegion(sprite);
            sprite.flip(true, false);
        }
        return new Piece(sprite, cx - sprite.getRegionWidth(), y);
    }

    void floorDetail(String name, int cx, int y) {
        ground.add(centered(name, cx, y, false));
    }

    void wall(String name, int cx, int y, boolean mirror) {
        if (name.equals("sarcophagus") || name.equals("books")) {
            architecture.add(centered("niche", cx, y - 2, false));
        } else if (name.equals("torch") || name.equals("brazier") || name.equals("shield")) {
            architecture.add(centered("socket", cx, y, false));
        }
        architecture.add(centered(name, cx, y, mirror));
    }

    void prop(String name, int cx, int y) {
        floorDetail("shadow", cx, y - 6);
        props.add(centered(name, cx, y, false));
    }

    private void floor(RoomDefinition map, RoomGeometry geometry) {
        int left = (int)(geometry.leftWall.x + geometry.leftWall.width);
        int bottom = (int)(geometry.bottomWall.y + geometry.bottomWall.height);
        int right = (int)geometry.rightWall.x, top = (int)geometry.gate.y;
        for (int y = bottom; y < top; y += TILE) {
            int row = (y - bottom) / TILE;
            for (int x = left; x < right; x += TILE) {
                int col = (x - left) / TILE;
                boolean rim = x == left || y == bottom || x + TILE >= right || y + TILE >= top;
                boolean weathered = RoomDecorations.weathered(map.id, col, row, rim);
                // The four-by-four source panels have continuous seams. Shift the whole panel per room.
                int cell = ((map.id - row) & 3) * 4 + ((map.id + col) & 3);
                TextureRegion tile = region("slab" + (cell + (weathered ? 16 : 0)));
                int w = Math.min(right - x, TILE), h = Math.min(top - y, TILE);
                ground.add(new Piece(new TextureRegion(tile, 0, 32 - h / 2, w / 2, h / 2), x, y));
            }
        }
        for (int x = left; x < right; x += TILE) {
            edge(x, bottom, Math.min(TILE, right - x), 2);
            edge(x, top - TILE, Math.min(TILE, right - x), 0);
        }
        for (int y = bottom; y < top; y += TILE) {
            edge(left, y, Math.min(TILE, top - y), 1);
            edge(right - TILE, y, Math.min(TILE, top - y), 3);
        }
    }

    private void edge(int x, int y, int length, int side) {
        TextureRegion strip;
        if (side == 1 || side == 3) {
            strip = new TextureRegion(common.findRegion(side == 1 ? "west" : "east"), 0, 0, 32, length / 2);
        } else {
            strip = new TextureRegion(common.findRegion("edge"), 0, 0, length / 2, 32);
            strip.flip(false, side == 2);
        }
        ground.add(new Piece(strip, x, y));
    }

    private void walls(RoomDefinition map, RoomGeometry geometry) {
        int top = (int)geometry.gate.y;
        int left = (int)(geometry.leftWall.x + geometry.leftWall.width);
        int right = (int)geometry.rightWall.x;
        for (int x = left; x < right; x += TILE) {
            int section = (x - left) / TILE;
            String face = (section + map.id) % 4 == 0 ? "face_upper_mossy"
                : (section + map.id) % 3 == 0 ? "face_lower_mid" : "face_upper_mid";
            wall(face, x + TILE / 2, top, false);
            wall("top_m068_ns", x + TILE / 2, 0, false);
        }
        for (int y = TILE; y < top; y += TILE) {
            int h = Math.min(top - y, TILE);
            TextureRegion part = new TextureRegion(region("top_m017_ew"), 0, 0, 32, h / 2);
            architecture.add(new Piece(part, left - TILE, y));
            architecture.add(new Piece(part, right, y));
        }
        wall("top_m020_nw_notch-se", left - 32, top, false);
        wall("top_m080_ne_notch-sw", right + 32, top, false);
        wall("top_m005_sw_notch-ne", left - 32, 0, false);
        wall("top_m065_es_notch-nw", right + 32, 0, false);
        Rectangle gate = geometry.gate;
        int cx = (int)(gate.x + gate.width / 2);
        closed = centered("gate", cx, top, false);
        open = centered("passage", cx, top, false);
    }

    void draw(SpriteBatch batch, boolean unlocked) {
        for (int i = 0; i < ground.size(); i++) ground.get(i).draw(batch);
        for (int i = 0; i < bases.size(); i++) bases.get(i).draw(batch);
        for (int i = 0; i < architecture.size(); i++) architecture.get(i).draw(batch);
        (unlocked ? open : closed).draw(batch);
    }
}

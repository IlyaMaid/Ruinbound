package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

import java.util.EnumMap;
import java.util.Locale;

final class RoomTiles {
    static final int TILE_SCALE = 2;

    private enum Tile {
        FLOOR_PLAIN, FLOOR_CRACKED, FLOOR_MOSS,
        WALL_NORTH_PLAIN, WALL_NORTH_MOSS, WALL_SOUTH_PLAIN, WALL_SOUTH_MOSS,
        WALL_WEST_PLAIN, WALL_WEST_MOSS, WALL_EAST_PLAIN, WALL_EAST_MOSS,
        CORNER_NORTHWEST, CORNER_NORTHEAST, CORNER_SOUTHWEST, CORNER_SOUTHEAST,
        WALL_NORTH_END_WEST, WALL_NORTH_END_EAST
    }

    private final EnumMap<Tile, Texture> textures = new EnumMap<>(Tile.class);
    private final RuinsVegetation vegetation = new RuinsVegetation();

    RoomTiles() {
        for (Tile tile : Tile.values()) {
            String name = tile.name().toLowerCase(Locale.ROOT);
            Texture texture = new Texture(Gdx.files.internal("tiles/" + name + ".png"));
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.put(tile, texture);
        }
    }

    void draw(SpriteBatch batch, RoomGeometry geometry, RoomDefinition.Region region) {
        boolean ruins = region == RoomDefinition.Region.RUINS;
        if (region == RoomDefinition.Region.CRYPT) batch.setColor(.57f, .76f, .67f, 1);
        if (region == RoomDefinition.Region.CASTLE) batch.setColor(.74f, .72f, .91f, 1);
        drawFloor(batch, geometry, ruins);
        Rectangle gate = geometry.gate;
        Texture plain = textures.get(Tile.FLOOR_PLAIN);
        int step = plain.getWidth() * TILE_SCALE;
        for (float x = gate.x; x < gate.x + gate.width; x += step) {
            drawPart(batch, plain, x, gate.y, Math.min(step, gate.x + gate.width - x),
                gate.height + 8f * TILE_SCALE, false, false);
        }
        drawWalls(batch, geometry, ruins);
        batch.setColor(1, 1, 1, 1);
    }

    private void drawFloor(SpriteBatch batch, RoomGeometry geometry, boolean ruins) {
        float left = geometry.leftWall.x + geometry.leftWall.width;
        float right = geometry.rightWall.x;
        float bottom = geometry.bottomWall.y + geometry.bottomWall.height;
        float top = geometry.gate.y;
        Texture plain = textures.get(Tile.FLOOR_PLAIN);
        int step = plain.getWidth() * TILE_SCALE;
        int columns = (int) Math.ceil((right - left) / step);
        int rows = (int) Math.ceil((top - bottom) / step);

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                float x = left + column * step;
                float y = bottom + row * step;
                boolean rightEdge = column == columns - 1;
                boolean moss = !ruins && ((column == 0 && (row == 0 || row % 2 == 1))
                    || (rightEdge && (row == 0 || row % 2 == 0))
                    || (row == 0 && column % 4 == 2));
                // Fixed grid coordinates make the pattern repeatable after a reset.
                boolean cracked = (column + 3 * row) % 11 == 4;
                Tile tile = moss ? Tile.FLOOR_MOSS : cracked ? Tile.FLOOR_CRACKED : Tile.FLOOR_PLAIN;
                drawPart(batch, textures.get(tile), x, y, Math.min(step, right - x),
                    Math.min(step, top - y), moss && rightEdge, moss && row == 0);
            }
        }
        if (ruins) vegetation.drawFloorEdges(batch, left, right, bottom, top);
    }

    private void drawWalls(SpriteBatch batch, RoomGeometry geometry, boolean ruins) {
        Rectangle gate = geometry.gate;
        Rectangle rightWall = geometry.rightWall;
        Rectangle bottomWall = geometry.bottomWall;
        Rectangle upperRightWall = geometry.upperRightWall;
        int sectionWidth = textures.get(Tile.WALL_NORTH_PLAIN).getWidth() * TILE_SCALE;
        float westX = geometry.leftWall.x;
        float eastX = rightWall.x + rightWall.width - sectionWidth;
        // The tall faces overhang the collision rectangles to show their depth.
        float northY = gate.y + gate.height + 4f * TILE_SCALE
            - textures.get(Tile.WALL_NORTH_PLAIN).getHeight() * TILE_SCALE;
        float southY = bottomWall.y - 8f * TILE_SCALE;
        float westEndX = gate.x - sectionWidth;
        float eastEndX = gate.x + gate.width;
        float westRunStart = Math.max(geometry.upperLeftWall.x, westX + sectionWidth);
        float eastRunEnd = Math.min(upperRightWall.x + upperRightWall.width, eastX);
        float sideBottom = bottomWall.y + bottomWall.height + 8f * TILE_SCALE;
        float sideTop = gate.y - 8f * TILE_SCALE;

        if (ruins) {
            vegetation.drawNorthRun(batch, westRunStart, westEndX, northY, false);
            vegetation.drawNorthRun(batch, eastEndX + sectionWidth, eastRunEnd, northY, true);
        } else {
            drawHorizontal(batch, Tile.WALL_NORTH_PLAIN, Tile.WALL_NORTH_MOSS, westRunStart, westEndX, northY, 1);
            drawHorizontal(batch, Tile.WALL_NORTH_PLAIN, Tile.WALL_NORTH_MOSS,
                eastEndX + sectionWidth, eastRunEnd, northY, 2);
        }
        drawHorizontal(batch, Tile.WALL_SOUTH_PLAIN, ruins ? Tile.WALL_SOUTH_PLAIN : Tile.WALL_SOUTH_MOSS,
            westX + sectionWidth, eastX, southY, 1);
        drawVertical(batch, Tile.WALL_WEST_PLAIN, ruins ? Tile.WALL_WEST_PLAIN : Tile.WALL_WEST_MOSS,
            westX, sideBottom, sideTop, 2);
        drawVertical(batch, Tile.WALL_EAST_PLAIN, ruins ? Tile.WALL_EAST_PLAIN : Tile.WALL_EAST_MOSS,
            eastX, sideBottom, sideTop, 0);

        drawTile(batch, Tile.CORNER_NORTHWEST, westX, northY);
        drawTile(batch, Tile.CORNER_NORTHEAST, eastX, northY);
        drawTile(batch, Tile.CORNER_SOUTHWEST, westX, southY);
        drawTile(batch, Tile.CORNER_SOUTHEAST, eastX, southY);
        drawTile(batch, Tile.WALL_NORTH_END_WEST, westEndX, northY);
        drawTile(batch, Tile.WALL_NORTH_END_EAST, eastEndX, northY);
        if (ruins) vegetation.drawWallEdges(batch, westX, rightWall.x + rightWall.width, northY, sideBottom);
    }

    private void drawHorizontal(SpriteBatch batch, Tile plain, Tile moss, float start, float end, float y, int phase) {
        int step = textures.get(plain).getWidth() * TILE_SCALE;
        for (float x = start; x < end; x += step, phase++) {
            Texture texture = textures.get(phase % 3 == 1 ? moss : plain);
            drawPart(batch, texture, x, y, Math.min(step, end - x), texture.getHeight() * TILE_SCALE, false, false);
        }
    }

    private void drawVertical(SpriteBatch batch, Tile plain, Tile moss, float x, float start, float end, int phase) {
        int step = textures.get(plain).getHeight() * TILE_SCALE;
        for (float y = start; y < end; y += step, phase++) {
            Texture texture = textures.get(phase % 3 == 1 ? moss : plain);
            drawPart(batch, texture, x, y, texture.getWidth() * TILE_SCALE, Math.min(step, end - y), false, false);
        }
    }

    private void drawTile(SpriteBatch batch, Tile tile, float x, float y) {
        Texture texture = textures.get(tile);
        drawPart(batch, texture, x, y, texture.getWidth() * TILE_SCALE, texture.getHeight() * TILE_SCALE, false, false);
    }

    private void drawPart(SpriteBatch batch, Texture texture, float x, float y,
                          float width, float height, boolean flipX, boolean flipY) {
        int sourceWidth = (int) (width / TILE_SCALE);
        int sourceHeight = (int) (height / TILE_SCALE);
        int sourceX = flipX ? texture.getWidth() - sourceWidth : 0;
        int sourceY = flipY ? 0 : texture.getHeight() - sourceHeight;
        batch.draw(texture, x, y, width, height, sourceX, sourceY, sourceWidth, sourceHeight, flipX, flipY);
    }

    void dispose() {
        vegetation.dispose();
        for (Texture texture : textures.values()) texture.dispose();
    }
}

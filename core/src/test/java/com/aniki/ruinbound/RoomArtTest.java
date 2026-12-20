package com.aniki.ruinbound;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.TextureAtlasData;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RoomArtTest {
    private static Map<String, TextureAtlasData.Region> page(String name) {
        FileHandle root = new FileHandle("../assets/rooms94");
        TextureAtlasData atlas = new TextureAtlasData(root.child(name + ".atlas"), root, false);
        assertEquals(1, atlas.getPages().size);
        TextureAtlasData.Page page = atlas.getPages().first();
        assertTrue(page.textureFile.exists());
        assertEquals(Texture.TextureFilter.Nearest, page.minFilter);
        assertEquals(Texture.TextureFilter.Nearest, page.magFilter);
        Map<String, TextureAtlasData.Region> regions = new HashMap<>();
        for (TextureAtlasData.Region r : atlas.getRegions()) {
            assertNull(regions.put(r.name, r));
            assertTrue(r.left >= 0 && r.top >= 0 && r.left + r.width <= page.width && r.top + r.height <= page.height);
        }
        return regions;
    }

    @Test
    void allThreeLocationsHaveNativeSlabsAndGateOpenings() {
        for (String name : new String[]{"forest", "crypt", "castle"}) {
            Map<String, TextureAtlasData.Region> atlas = page(name);
            for (int i = 0; i < 32; i++) {
                TextureAtlasData.Region slab = atlas.get("slab" + i);
                assertEquals(32, slab.width);
                assertEquals(32, slab.height);
            }
            for (String state : new String[]{"passage", "gate"}) {
                TextureAtlasData.Region gate = atlas.get(state);
                // Both jambs are six source pixels wide.
                assertEquals(new RoomGeometry(Campaign.ROOMS[0]).gate.width, (gate.width - 12) * RoomTiles.TILE_SCALE);
            }
        }
    }

    @Test
    void coverFitsEveryFootprintAndChestKeepsItsPivot() {
        Map<String, TextureAtlasData.Region> shared = page("common");
        assertEquals(shared.get("chest").width, shared.get("opened").width);
        assertEquals(shared.get("chest").height, shared.get("opened").height);
        for (RoomDefinition map : Campaign.ROOMS) {
            Map<String, TextureAtlasData.Region> local = page(map.id <= 4 ? "forest" : map.id <= 8 ? "crypt" : "castle");
            int column = 0;
            for (RoomObstacle base : map.cover) {
                TextureAtlasData.Region art = base.kind == RoomObstacle.Kind.CRATE ? shared.get("crate")
                    : local.get(map.id <= 4 ? "broken" + column++ % 2 : "pillar");
                assertEquals(base.width, art.width * RoomTiles.TILE_SCALE);
                assertTrue(art.height * RoomTiles.TILE_SCALE > base.height);
            }
        }
    }

    @Test
    void everyFloorUsesBothMaterialsAndIsStableOnReentry() {
        for (RoomDefinition map : Campaign.ROOMS) {
            int cols = (map.width - 128) / RoomTiles.TILE;
            int rows = (map.height - 128 + RoomTiles.TILE - 1) / RoomTiles.TILE;
            int aged = 0;
            for (int x = 0; x < cols; x++) {
                for (int y = 0; y < rows; y++) {
                    boolean rim = x == 0 || y == 0 || x == cols - 1 || y == rows - 1;
                    boolean weathered = RoomDecorations.weathered(map.id, x, y, rim);
                    assertEquals(weathered, RoomDecorations.weathered(map.id, x, y, rim));
                    if (weathered) aged++;
                }
            }
            assertTrue(aged > 0 && aged < cols * rows, "Floor variation in " + map.id);
        }
    }
}

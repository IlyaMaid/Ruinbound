package com.aniki.ruinbound;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest;

/** Inspect the running game's manager without issuing any load requests or exposing it to game code. */
final class VoxelTextureCheck {
    private final AssetManager manager;
    private final Map<String, Texture> previous = new HashMap<>();
    private final Set<String> seen = new HashSet<>();
    private final Set<String> environment = new HashSet<>();

    VoxelTextureCheck(Ruinbound app) {
        try {
            Field assets = Ruinbound.class.getDeclaredField("assets");
            Field owner = AssetLoader.class.getDeclaredField("manager");
            assets.setAccessible(true);
            owner.setAccessible(true);
            manager = (AssetManager) owner.get(assets.get(app));
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    void check(GameSession game) {
        Map<String, Texture> current = new HashMap<>();
        long bytes = 0, roomBytes = 0, total = 0;
        int pages = 0;
        String region = game.roomNumber <= 4 ? "forest" : game.roomNumber <= 8 ? "crypt" : "castle";
        String group = game.enemies[0].type.boss ? "bosses" :
            game.roomNumber < 4 ? "forest" : game.roomNumber < 8 ? "crypt" : "castle";
        for (String path : manager.getAssetNames()) {
            if (!manager.isLoaded(path, Texture.class)) continue;
            Texture texture = manager.get(path, Texture.class);
            current.put(path, texture);
            long size = (long) texture.getWidth() * texture.getHeight() * 4;
            total += size;
            if (path.startsWith("rooms94/")) {
                if ((!path.equals("rooms94/common.png") && !path.equals("rooms94/" + region + ".png"))
                    || manager.getReferenceCount(path) != 1
                    || texture.getMinFilter() != Nearest || texture.getMagFilter() != Nearest) {
                    throw new AssertionError("Unexpected environment texture: " + path);
                }
                if (!environment.add(path) && previous.get(path) != texture) throw new AssertionError("Reload: " + path);
                roomBytes += size;
                pages++;
            }
            if (!path.startsWith("voxel93/")) continue;
            if (path.endsWith("/orb.png")) {
                if (texture.getWidth() != 48 || texture.getHeight() != 16) throw new AssertionError(path);
            } else if (texture.getHeight() != 320 || texture.getWidth() % 80 != 0) {
                throw new AssertionError("Invalid directional sheet: " + path);
            }
            if (!path.startsWith("voxel93/" + group + "/") || manager.getReferenceCount(path) != 1
                || texture.getMinFilter() != Nearest || texture.getMagFilter() != Nearest) {
                throw new AssertionError("Unexpected residency, reference count or filter: " + path);
            }
            if (seen.contains(path) && previous.get(path) != texture) throw new AssertionError("Reload: " + path);
            seen.add(path);
            bytes += size;
        }
        for (Map.Entry<String, Texture> entry : previous.entrySet()) {
            String path = entry.getKey();
            Texture texture = entry.getValue();
            if (current.get(path) == texture) continue;
            if ((!path.startsWith("voxel93/") && !path.startsWith("rooms94/")) || texture.getTextureObjectHandle() != 0) {
                throw new AssertionError("Shared texture lost or old GL handle still live: " + path);
            }
        }
        if (bytes == 0) throw new AssertionError("Empty room texture set");
        if (pages != 2) throw new AssertionError("Expected common and regional atlas pages, found " + pages);
        if (!previous.equals(current)) {
            System.out.println("Voxel room " + game.roomNumber + ", RGBA8888 bytes " + bytes
                + ", distinct sheets so far " + seen.size() + ", environment " + roomBytes
                + ", all managed textures " + current.size() + ", RGBA8888 equivalent " + total);
        }
        previous.clear();
        previous.putAll(current);
    }

    void finish() {
        if (environment.size() != 4) throw new AssertionError("Missing environment pages");
        if (seen.size() != 135) throw new AssertionError("Expected 135 sheets, saw " + seen.size());
    }
}

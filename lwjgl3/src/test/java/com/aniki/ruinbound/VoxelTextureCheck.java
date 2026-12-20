package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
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
    private final Set<String> loaded = new HashSet<>();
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

    void checkMenu() {
        int count = 0;
        for (String path : manager.getAssetNames()) {
            if (!manager.isLoaded(path, Texture.class)) continue;
            if (!path.startsWith("ui95/")) throw new AssertionError("Early load: " + path);
            count++;
        }
        if (count != 3) throw new AssertionError("Menu textures: " + count);
    }

    void checkEquipment(GameScreen play) {
        GameSession game = play.session;
        for (Weapon weapon : Weapon.values()) {
            game.weaponSlots[0] = weapon;
            game.activeSlot = 0;
            play.render(0);
            check(game);
            game.activeSlot = 1;
            play.render(0);
            check(game);
        }
        play.restart();
    }

    void check(GameSession game) {
        Map<String, Texture> current = new HashMap<>();
        long bytes = 0, roomBytes = 0, total = 0;
        int pages = 0, uiPages = 0;
        String region = game.roomNumber <= 4 ? "forest" : game.roomNumber <= 8 ? "crypt" : "castle";
        String group = game.enemies[0].type.boss ? "bosses" :
            game.roomNumber < 4 ? "forest" : game.roomNumber < 8 ? "crypt" : "castle";
        for (String path : manager.getAssetNames()) {
            if (!manager.isLoaded(path, Texture.class)) continue;
            Texture texture = manager.get(path, Texture.class);
            current.put(path, texture);
            loaded.add(path);
            if (previous.containsKey(path) && previous.get(path) != texture) {
                throw new AssertionError("Reloaded resident texture: " + path);
            }
            if (path.startsWith("hero/warden/sheets/") && !path.endsWith("/fingers.png")
                && !path.endsWith("/unarmed.png") && !path.endsWith("/" + game.weaponSlots[0].spriteName + ".png")
                && !path.endsWith("/" + game.weaponSlots[1].spriteName + ".png")) {
                throw new AssertionError("Unequipped sheet: " + path);
            }
            if (manager.getReferenceCount(path) != 1 || texture.getMinFilter() != Nearest
                || texture.getMagFilter() != Nearest || texture.getTextureData().useMipMaps()) {
                throw new AssertionError("Unexpected texture settings: " + path);
            }
            long size = (long) texture.getWidth() * texture.getHeight() * 4;
            total += size;
            if (path.startsWith("ui95/")) uiPages++;
            if (path.startsWith("rooms94/")) {
                if (!path.equals("rooms94/common.png") && !path.equals("rooms94/" + region + ".png")) {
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
            if (!path.startsWith("voxel93/" + group + "/")) {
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
            if ((!path.startsWith("voxel93/") && !path.startsWith("rooms94/")
                && !path.startsWith("hero/warden/sheets/")) || texture.getTextureObjectHandle() != 0) {
                throw new AssertionError("Shared texture lost or old GL handle still live: " + path);
            }
        }
        if (bytes == 0) throw new AssertionError("Empty room texture set");
        if (uiPages != 3) throw new AssertionError("Expected scenery, font and UI atlas, found " + uiPages);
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
        for (String path : Gdx.files.internal("assets.txt").readString("UTF-8").split("\\s+")) {
            if (path.endsWith(".png") && !loaded.contains(path)) throw new AssertionError("Unused PNG: " + path);
        }
        System.out.println("Distinct managed textures: " + loaded.size());
        if (environment.size() != 4) throw new AssertionError("Missing environment pages");
        if (seen.size() != 126) throw new AssertionError("Expected 126 sheets, saw " + seen.size());
    }
}

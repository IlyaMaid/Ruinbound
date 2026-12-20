package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Owns only the roster's sheets. The Warden, UI and room assets have application lifetime. */
final class EnemyArt {
    private static final String ROOT = "voxel93/";
    private static final String[] LAYERS = {"body", "weapon", "shield", "fingers", "fx"};
    private final AssetLoader assets;
    private final JsonValue roster;
    private final Map<String, Texture> sheets = new HashMap<>();
    private final Map<JsonValue, TextureRegion[]> layers = new IdentityHashMap<>();
    private final Map<EnemyType, EnemyAnimation.Model> models = new EnumMap<>(EnemyType.class);
    private final Map<EnemyType, Orb> shots = new EnumMap<>(EnemyType.class);
    private EnemyAnimation.Model darkKnight;
    private RoomDefinition.Region region;
    private boolean boss;

    EnemyArt(AssetLoader assets) {
        this.assets = assets;
        roster = assets.json(ROOT + "roster.json");
    }

    void prepare(RoomDefinition map) {
        boolean bossRoom = map.spawns[0].type.boss;
        if (region == map.region && boss == bossRoom) return;
        String location = map.region == RoomDefinition.Region.RUINS ? "forest"
            : map.region == RoomDefinition.Region.CRYPT ? "crypt" : "castle";

        // Collect the next set before unloading. A sheet shared by two sets stays resident.
        Set<String> needed = new HashSet<>();
        List<JsonValue> selected = new ArrayList<>();
        for (JsonValue character : roster.get("characters")) {
            if (!location.equals(character.getString("location"))) continue;
            EnemyType role = EnemyType.valueOf(character.getString("role"));
            if (role.boss != bossRoom) continue;
            selected.add(character);
            for (JsonValue clip : character.get("clips")) {
                for (String layer : LAYERS) {
                    if (clip.has(layer)) needed.add(clip.getString(layer));
                }
            }
            JsonValue shot = roster.get("projectiles").get(character.name);
            if (shot != null) needed.add(shot.getString("path"));
        }
        layers.clear();
        models.clear();
        shots.clear();
        darkKnight = null;
        sheets.keySet().removeIf(path -> {
            if (needed.contains(path)) return false;
            assets.unloadTexture(ROOT + path);
            return true;
        });
        for (String path : needed) {
            if (!sheets.containsKey(path)) sheets.put(path, assets.texture(ROOT + path));
        }
        for (JsonValue character : selected) {
            EnemyType role = EnemyType.valueOf(character.getString("role"));
            EnemyAnimation.Model model = new EnemyAnimation.Model(character);
            if (model.id.equals("dark_knight")) darkKnight = model;
            else models.put(role, model);
            for (JsonValue clip : character.get("clips")) {
                for (JsonValue frame : clip.get("frames")) layers.put(frame, regions(clip, frame));
            }
            JsonValue shot = roster.get("projectiles").get(character.name);
            if (shot != null) shots.put(role, new Orb(sheets.get(shot.getString("path")), shot));
        }
        region = map.region;
        boss = bossRoom;
    }

    EnemyAnimation.Model model(EnemyType type, int knightIndex) {
        return type == EnemyType.KNIGHT && knightIndex % 2 == 1 ? darkKnight : models.get(type);
    }

    private TextureRegion[] regions(JsonValue clip, JsonValue frame) {
        JsonValue rect = frame.get("rect"), order = frame.get("order");
        TextureRegion[] result = new TextureRegion[order.size];
        boolean behind = frame.getString("z").equals("behind");
        boolean bodyDrawn = false;
        int i = 0;
        for (JsonValue layer : order) {
            String name = layer.asString();
            // The authored order already accounts for z, including the opposite side of the shield.
            if (name.equals("weapon") && bodyDrawn == behind) {
                throw new IllegalArgumentException("Invalid weapon order in " + clip.getString("body"));
            }
            if (name.equals("body")) bodyDrawn = true;
            result[i++] = new TextureRegion(sheets.get(clip.getString(name)),
                rect.getInt(0), rect.getInt(1), rect.getInt(2), rect.getInt(3));
        }
        return result;
    }

    void draw(SpriteBatch batch, EnemyAnimation animation) {
        JsonValue frame = animation.frame();
        JsonValue feet = frame.get("feet");
        int scale = animation.model.scale;
        int left = Math.round(animation.cx - feet.getInt(0) * scale);
        int bottom = Math.round(animation.feetY - (80 - feet.getInt(1)) * scale);
        for (TextureRegion layer : layers.get(frame)) {
            batch.draw(layer, left, bottom, 80 * scale, 80 * scale);
        }
    }

    void drawShot(SpriteBatch batch, Projectile shot, float ageMs) {
        EnemyType caster = shot.volley != null ? EnemyType.CROWN
            : shot.art == ProjectileArt.ARROW ? EnemyType.RUNE_ARCHER : EnemyType.MAGE;
        Orb orb = shots.get(caster);
        batch.draw(orb.frame(ageMs), shot.x - orb.centerX, shot.y - orb.centerY);
    }

    private static final class Orb {
        final TextureRegion[] frames;
        final int centerX, centerY;
        final int[] ms;
        final int duration;

        Orb(Texture sheet, JsonValue data) {
            frames = TextureRegion.split(sheet, 16, 16)[0];
            centerX = data.get("center").getInt(0);
            centerY = data.get("center").getInt(1);
            ms = data.get("ms").asIntArray();
            int total = 0;
            for (int time : ms) total += time;
            duration = total;
        }

        TextureRegion frame(float ageMs) {
            float t = ageMs % duration;
            int i = 0;
            while (i + 1 < ms.length && t >= ms[i]) t -= ms[i++];
            return frames[i];
        }
    }
}

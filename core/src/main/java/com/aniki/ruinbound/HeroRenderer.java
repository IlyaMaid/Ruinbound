package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.JsonValue;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import static com.aniki.ruinbound.GameSession.SQUARE_SIZE;
import static com.aniki.ruinbound.RoomTiles.TILE_SCALE;

final class HeroRenderer {
    private static final String ROOT = "hero/warden/";

    private static final class Sheets {
        final Texture body, fingers;
        final JsonValue paths;
        final EnumMap<Weapon, Texture> weapons = new EnumMap<>(Weapon.class);

        Sheets(AssetLoader assets, JsonValue clip) {
            body = assets.texture(ROOT + clip.getString("body"));
            fingers = assets.texture(ROOT + clip.getString("fingers"));
            paths = clip.get("weapons");
        }

        void equip(AssetLoader assets, Weapon weapon) {
            if (weapons.containsKey(weapon)) return;
            String path = paths.getString(weapon.spriteName, null);
            if (path != null) weapons.put(weapon, assets.texture(ROOT + path));
        }

        void release(AssetLoader assets, Weapon weapon) {
            if (weapons.remove(weapon) != null) {
                assets.unloadTexture(ROOT + paths.getString(weapon.spriteName));
            }
        }
    }

    private final AssetLoader assets;
    private Weapon first, second;
    private final SpriteBatch batch;
    private final WeaponRenderer weapons;
    private final HeroAnimation animation;
    private final Map<String, Sheets> sheets = new HashMap<>();
    private final Vector2 grip = new Vector2();
    private final int feetX, feetY;

    HeroRenderer(SpriteBatch batch, AssetLoader assets, WeaponRenderer weapons) {
        this.assets = assets;
        this.batch = batch;
        this.weapons = weapons;
        JsonValue data = assets.json(ROOT + "hero.json");
        feetX = data.get("feet").getInt(0);
        feetY = data.get("feet").getInt(1);
        animation = new HeroAnimation(data);
        for (JsonValue clip : data.get("clips")) sheets.put(clip.name, new Sheets(assets, clip));
    }

    // Only inventory changes touch the manager. Switching active slots never loads a sheet.
    void prepare(Weapon a, Weapon b) {
        if (first == a && second == b) return;
        for (Sheets clip : sheets.values()) {
            if (first != null && first != a && first != b) clip.release(assets, first);
            if (second != null && second != a && second != b) clip.release(assets, second);
            clip.equip(assets, a);
            clip.equip(assets, b);
        }
        first = a;
        second = b;
    }

    boolean playingDeath() {
        return animation.playingDeath();
    }

    void draw(GameSession game, float delta) {
        animation.update(game, delta);
        JsonValue frame = animation.frame();
        JsonValue rect = frame.get("rect");
        Sheets art = sheets.get(animation.action);
        float left = Math.round(game.x + SQUARE_SIZE / 2f - feetX * TILE_SCALE);
        float top = Math.round(game.y + feetY * TILE_SCALE);
        boolean behind = frame.getString("z").equals("behind");
        boolean armed = frame.getBoolean("visible");
        if (armed && behind) drawWeapon(game, art, frame, left, top);
        drawCell(art.body, rect, left, top);
        if (armed && !behind) {
            drawWeapon(game, art, frame, left, top);
            drawCell(art.fingers, rect, left, top);
        }
    }

    private void drawCell(Texture sheet, JsonValue rect, float left, float top) {
        int w = rect.getInt(2), h = rect.getInt(3);
        batch.draw(sheet, left, top - h * TILE_SCALE, w * TILE_SCALE, h * TILE_SCALE,
            rect.getInt(0), rect.getInt(1), w, h, false, false);
    }

    private void drawWeapon(GameSession game, Sheets art, JsonValue frame, float left, float top) {
        Weapon weapon = game.weaponSlots[game.activeSlot];
        JsonValue hand = frame.get("hands").get(frame.getString("activeHand"));
        grip.set(left + (hand.getInt(0) + 0.5f) * TILE_SCALE, top - (hand.getInt(1) + 0.5f) * TILE_SCALE);
        Texture sheet = art.weapons.get(weapon);
        if (sheet == null) {
            // The spear, hunter bow and sabre still use their original held sprites.
            HeroAttack attack = animation.action.equals("damage") || animation.action.equals("death")
                ? null : game.heroAttack;
            float duration = attack == null ? 0 : game.heroAttackReleased ? attack.recovery() : attack.windup();
            weapons.drawHeld(weapon, animation.direction, grip, attack == null ? null : attack.direction,
                game.heroAttackTime, duration, game.heroAttackReleased);
            return;
        }

        // Match the cropped sprite's grip to the centre of the active hand pixel.
        JsonValue overlay = frame.get("weapon").get(weapon.spriteName);
        JsonValue bounds = overlay.get("bounds");
        JsonValue origin = overlay.get("gripInBounds");
        JsonValue rect = frame.get("rect");
        int w = bounds.getInt(2), h = bounds.getInt(3);
        float x = grip.x - (origin.getInt(0) + 0.5f) * TILE_SCALE;
        float y = grip.y - (h - origin.getInt(1) - 0.5f) * TILE_SCALE;
        batch.draw(sheet, x, y, w * TILE_SCALE, h * TILE_SCALE,
            rect.getInt(0) + bounds.getInt(0), rect.getInt(1) + bounds.getInt(1), w, h, false, false);
    }
}

package com.aniki.ruinbound;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import static com.aniki.ruinbound.GameSession.SQUARE_SIZE;

final class HeroRenderer {
    private final SpriteBatch batch;
    private final WeaponRenderer weapons;
    private final Vector2 heroGrip = new Vector2();
    private final TextureRegion[] heroIdle;
    private final TextureRegion[][] heroWalk;

    HeroRenderer(SpriteBatch batch, AssetLoader assets, WeaponRenderer weapons) {
        this.batch = batch;
        this.weapons = weapons;
        heroIdle = idleFrames(assets.texture("hero-idle.png"));
        heroWalk = assets.frames("hero-walk.png",
            heroIdle[0].getRegionWidth(), heroIdle[0].getRegionHeight());
    }

    private TextureRegion[] idleFrames(Texture sheet) {
        return TextureRegion.split(sheet, sheet.getWidth() / HeroPose.DIRECTION_COUNT, sheet.getHeight())[0];
    }

    void draw(GameSession game, boolean animate) {
        Vector2 facing = animate && game.heroAttack != null ? game.heroAttack.direction : game.facing;
        int direction = HeroPose.directionIndex(facing);
        TextureRegion heroFrame = game.heroWalkFrame < 0 ? heroIdle[direction] : heroWalk[direction][game.heroWalkFrame];
        drawHeroPose(game, heroFrame, animate);
        HeroPose.locateGrip(heroGrip, game.x + SQUARE_SIZE / 2f, game.y,
            heroFrame.getRegionWidth(), heroFrame.getRegionHeight(), direction, game.heroWalkFrame);
        drawHeldWeapon(game, direction, animate);
    }

    private void drawActor(TextureRegion frame, float feetX, float feetY, int solePadding) {
        float width = frame.getRegionWidth() * RoomTiles.TILE_SCALE;
        float height = frame.getRegionHeight() * RoomTiles.TILE_SCALE;
        batch.draw(frame, feetX - width / 2f, feetY - solePadding * RoomTiles.TILE_SCALE, width, height);
    }

    private void drawHeroPose(GameSession game, TextureRegion frame, boolean animate) {
        float feetX = game.x + SQUARE_SIZE / 2f;
        int lean = 0;
        if (animate && game.heroAttack != null) {
            if (game.heroAttack.weapon.ranged) {
                if (game.heroAttackReleased) lean = -MathUtils.round(2f * (1f - game.heroAttackTime / game.heroAttack.recovery()));
            } else {
                int reach = game.heroAttack.weapon == Weapon.HEAVY_SWORD ? 2 : 1;
                lean = game.heroAttackReleased ? MathUtils.round(reach * (1f - game.heroAttackTime / game.heroAttack.recovery()))
                    : -MathUtils.round(reach * game.heroAttackTime / game.heroAttack.windup());
            }
        }
        if (lean == 0) {
            drawActor(frame, feetX, game.y, HeroPose.SOLE_PADDING);
            return;
        }

        // Lean with the attack using the head and shoulders, keeping the hand and feet fixed.
        int scale = RoomTiles.TILE_SCALE;
        int headRows = 12;
        int shoulderRows = 5;
        float left = feetX - frame.getRegionWidth() * scale / 2f;
        float bottom = game.y - HeroPose.SOLE_PADDING * scale;
        float headShift = game.heroAttack.direction.x * lean * scale;
        float topShift = game.heroAttack.direction.y * lean * scale;
        drawHeroBand(frame, left, bottom, headRows + shoulderRows,
            frame.getRegionHeight() - headRows - shoulderRows, 0f);
        drawHeroBand(frame, left + headShift / 2f, bottom, headRows, shoulderRows, 0f);
        drawHeroBand(frame, left + headShift, bottom, 0, headRows, topShift);
    }

    private void drawHeroBand(TextureRegion frame, float left, float bottom, int row, int rows, float heightOffset) {
        int scale = RoomTiles.TILE_SCALE;
        float bandY = bottom + (frame.getRegionHeight() - row - rows) * scale;
        batch.draw(frame.getTexture(), left, bandY, frame.getRegionWidth() * scale, rows * scale + heightOffset,
            frame.getRegionX(), frame.getRegionY() + row, frame.getRegionWidth(), rows, false, false);
    }

    private void drawHeldWeapon(GameSession game, int direction, boolean animate) {
        Weapon weapon = game.weaponSlots[game.activeSlot];
        HeroAttack attack = animate && game.heroAttack != null && game.heroAttack.weapon == weapon ? game.heroAttack : null;
        float duration = attack == null ? 0f : game.heroAttackReleased ? attack.recovery() : attack.windup();
        weapons.drawHeld(weapon, direction, heroGrip,
            attack == null ? null : attack.direction, game.heroAttackTime, duration, game.heroAttackReleased);
    }
}

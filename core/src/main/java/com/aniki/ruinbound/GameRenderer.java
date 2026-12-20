package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.EnumMap;

import com.aniki.ruinbound.GameSession.Enemy;
import com.aniki.ruinbound.GameSession.EnemyAttackState;
import com.aniki.ruinbound.GameSession.EnemyType;
import com.aniki.ruinbound.GameSession.FloorWeapon;
import com.aniki.ruinbound.GameSession.HeroAttack;
import com.aniki.ruinbound.GameSession.Projectile;
import com.aniki.ruinbound.GameSession.ProjectileArt;
import com.aniki.ruinbound.GameSession.ShotOwner;
import com.aniki.ruinbound.GameSession.Weapon;

import static com.aniki.ruinbound.HudRenderer.LABEL_HEIGHT;
import static com.aniki.ruinbound.HudRenderer.LABEL_WIDTH;
import static com.aniki.ruinbound.GameSession.ATTACK_DURATION;
import static com.aniki.ruinbound.GameSession.HERO_MAX_HP;
import static com.aniki.ruinbound.GameSession.SQUARE_SIZE;
import static com.aniki.ruinbound.GameSession.WORLD_HEIGHT;
import static com.aniki.ruinbound.GameSession.WORLD_WIDTH;

final class GameRenderer {

    private static class WeaponArt {
        final Texture held;
        final Texture floor;
        final Texture slot;

        WeaponArt(Texture held, Texture floor, Texture slot) {
            this.held = held;
            this.floor = floor;
            this.slot = slot;
        }

        void dispose() {
            held.dispose();
            floor.dispose();
            slot.dispose();
        }
    }

    private final EnumMap<Weapon, WeaponArt> weaponArt = new EnumMap<>(Weapon.class);
    private final Vector2 heroGrip = new Vector2();
    private final SpriteBatch roomBatch;
    private final RoomTiles roomTiles;
    private final WeaponRenderer weaponRenderer;
    private final HudRenderer hudRenderer;
    private final Texture gateClosedTexture;
    private final Texture gateOpenTexture;
    private final Texture crateTexture;
    private final Texture chestClosedTexture;
    private final Texture chestOpenTexture;
    private final TextureRegion[] heroIdle;
    private final TextureRegion[][] heroWalk;
    private final Texture heroArrow;
    private final Texture magicOrb;
    private final EnemyRenderer enemyRenderer;
    private final Texture column;
    private final BitmapFont hudFont;
    private final ShapeRenderer shapes;

    GameRenderer(GameSession game) {
        roomBatch = new SpriteBatch();
        roomTiles = new RoomTiles(game.leftWall, game.rightWall, game.bottomWall, game.upperLeftWall,
            game.upperRightWall, game.gate);
        gateClosedTexture = loadPixelTexture("gate-closed.png");
        gateOpenTexture = loadPixelTexture("gate-open.png");
        crateTexture = loadPixelTexture("cover-crate.png");
        chestClosedTexture = loadPixelTexture("chest-closed.png");
        chestOpenTexture = loadPixelTexture("chest-open.png");
        heroIdle = loadIdleFrames("hero-idle.png");
        heroWalk = TextureRegion.split(loadPixelTexture("hero-walk.png"),
            heroIdle[0].getRegionWidth(), heroIdle[0].getRegionHeight());
        heroArrow = loadPixelTexture("hero-arrow.png");
        magicOrb = loadPixelTexture("fx/mage-orb.png");
        enemyRenderer = new EnemyRenderer();
        column = loadPixelTexture("column.png");
        loadWeaponArt();
        hudFont = HudFont.load();
        shapes = new ShapeRenderer();
        weaponRenderer = new WeaponRenderer(roomBatch, heroArrow);
        hudRenderer = new HudRenderer(roomBatch, shapes, hudFont);
    }

    private Texture loadPixelTexture(String fileName) {
        Texture texture = new Texture(Gdx.files.internal(fileName));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }

    private void loadWeaponArt() {
        for (Weapon weapon : Weapon.values()) {
            String name = weapon.spriteName;
            weaponArt.put(weapon, new WeaponArt(loadPixelTexture(name + "-held.png"),
                loadPixelTexture(name + "-floor.png"), loadPixelTexture(name + "-slot.png")));
        }
    }

    private TextureRegion[] loadIdleFrames(String fileName) {
        Texture sheet = loadPixelTexture(fileName);
        return TextureRegion.split(sheet, sheet.getWidth() / HeroPose.DIRECTION_COUNT, sheet.getHeight())[0];
    }

    private final Matrix4 screen = new Matrix4();
    private final Matrix4 world = new Matrix4();

    void setProjection(Matrix4 projection) {
        screen.set(projection);
    }

    private void project(Matrix4 projection) {
        roomBatch.setProjectionMatrix(projection);
        shapes.setProjectionMatrix(projection);
    }

    void draw(GameSession game, boolean mobile) {
        boolean finished = game.heroHp == 0 || game.roomCompleted;
        float scrollX = MathUtils.clamp(game.x + SQUARE_SIZE/2 - WORLD_WIDTH/2, 0, game.map.width - WORLD_WIDTH);
        float scrollY = MathUtils.clamp(game.y + SQUARE_SIZE/2 - WORLD_HEIGHT/2, 0, game.map.height - WORLD_HEIGHT);
        project(world.set(screen).translate(-Math.round(scrollX), -Math.round(scrollY), 0));
        ScreenUtils.clear(0.11f, 0.14f, 0.115f, 1f);
        roomBatch.begin();
        if (game.map.region == Campaign.Region.CRYPT) roomBatch.setColor(.57f,.76f,.67f,1);
        if (game.map.region == Campaign.Region.CASTLE) roomBatch.setColor(.74f,.72f,.91f,1);
        roomTiles.draw(roomBatch, game.map.region == Campaign.Region.RUINS);
        roomBatch.setColor(1,1,1,1);
        drawProp(game.room.isGateOpen() ? gateOpenTexture : gateClosedTexture, game.gate);
        roomBatch.end();

        if (!finished && game.attackTime > 0f) {
            beginBlendedShapes();
            weaponRenderer.drawSwordTrail(shapes, game.attackArea.getTransformedVertices(),
                game.heavySwordTrail, game.attackTime / ATTACK_DURATION);
            shapes.end();
        }

        roomBatch.begin();
        for (Rectangle cover : game.map.cover) {
            drawProp(cover instanceof Campaign.Column ? column : crateTexture, cover);
        }
        if (game.room.hasChest()) {
            drawProp(game.room.isChestOpen() ? chestOpenTexture : chestClosedTexture, game.room.chestBounds());
        }
        drawFloorWeaponSprites(game);
        roomBatch.end();

        beginBlendedShapes();
        if (!finished) {
            for (Enemy enemy : game.enemies) {
                if (enemy.hp > 0 && enemy.warning()) drawEnemyWarning(enemy);
            }
        }
        shapes.end();

        roomBatch.begin();
        for (Enemy enemy : game.enemies) {
            if (enemy.hp == 0) continue;
            if (!finished && enemy.attackState == EnemyAttackState.MELEE_WINDUP) {
                roomBatch.setColor(1f, 0.72f, 0.43f, 1f);
            } else if (!finished && enemy.attackState == EnemyAttackState.RANGED_WINDUP) {
                roomBatch.setColor(0.90f, 0.64f, 1f, 1f);
            }
            enemyRenderer.draw(roomBatch, enemy);
            roomBatch.setColor(1f, 1f, 1f, 1f);
        }
        int direction = HeroPose.directionIndex(game.heroAttack == null || finished ? game.facing : game.heroAttack.direction);
        TextureRegion heroFrame = game.heroWalkFrame < 0 ? heroIdle[direction] : heroWalk[direction][game.heroWalkFrame];
        drawHeroPose(game, heroFrame, !finished);
        HeroPose.locateGrip(heroGrip, game.x + SQUARE_SIZE / 2f, game.y,
            heroFrame.getRegionWidth(), heroFrame.getRegionHeight(), direction, game.heroWalkFrame);
        drawHeldWeapon(game, direction, !finished);
        drawProjectiles(game);
        roomBatch.end();

        roomBatch.begin();
        if (!finished) drawLootLabels(game, mobile);
        roomBatch.end();
        project(screen);
        beginBlendedShapes();
        if (finished || game.paused) {
            shapes.setColor(0.07f, 0.08f, 0.11f, 0.72f);
            shapes.rect(0f, 0f, WORLD_WIDTH, WORLD_HEIGHT);
            shapes.setColor(.88f,.68f,.32f,1);
            shapes.rect(170,134,300,212);
            shapes.setColor(.06f,.12f,.15f,1);
            shapes.rect(173,137,294,206);
        }
        Enemy boss = game.enemies[0].type.boss ? game.enemies[0] : null;
        if (boss != null && !finished) {
            shapes.setColor(.09f,.06f,.09f,.92f);
            shapes.rect(196,448,248,28);
            shapes.setColor(.78f,.24f,.23f,1);
            shapes.rect(200,451,240f*boss.hp/boss.type.health,6);
        }
        if (!mobile) hudRenderer.drawBackground(game.heroHp, HERO_MAX_HP, game.activeSlot, game.weaponSlots.length);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        roomBatch.begin();
        if (boss != null && !finished) hudFont.draw(roomBatch,boss.type.title+"  "+boss.hp+"/"+boss.type.health,
            196,473,248,com.badlogic.gdx.utils.Align.center,false);
        if (mobile) {
            roomBatch.end();
            return;
        }
        if (game.paused) {
            drawPanelText("Пауза", 264f);
            drawPanelText("Esc · продолжить   /   R · начать заново", 230f);
        }
        hudRenderer.drawHealthText(game.heroHp, HERO_MAX_HP);
        hudFont.draw(roomBatch, game.roomNumber + "/" + GameSession.ROOM_COUNT, 534f, 19f);
        for (int slot = 0; slot < game.weaponSlots.length; slot++) {
            Weapon weapon = game.weaponSlots[slot];
            hudRenderer.drawSlotContent(slot, weaponArt.get(weapon).slot, weapon);
        }
        if (finished) {
            drawPanelText(game.roomCompleted ? "Победа" : "Поражение", 264f);
            drawPanelText("R · начать заново", 230f);
        }
        roomBatch.end();
    }

    private void drawActor(TextureRegion frame, float feetX, float feetY, int solePadding) {
        float width = frame.getRegionWidth() * RoomTiles.TILE_SCALE;
        float height = frame.getRegionHeight() * RoomTiles.TILE_SCALE;
        roomBatch.draw(frame, feetX - width / 2f, feetY - solePadding * RoomTiles.TILE_SCALE, width, height);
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
        roomBatch.draw(frame.getTexture(), left, bandY, frame.getRegionWidth() * scale, rows * scale + heightOffset,
            frame.getRegionX(), frame.getRegionY() + row, frame.getRegionWidth(), rows, false, false);
    }

    private void drawHeldWeapon(GameSession game, int direction, boolean animate) {
        Weapon weapon = game.weaponSlots[game.activeSlot];
        HeroAttack attack = animate && game.heroAttack != null && game.heroAttack.weapon == weapon ? game.heroAttack : null;
        float duration = attack == null ? 0f : game.heroAttackReleased ? attack.recovery() : attack.windup();
        weaponRenderer.drawHeld(weaponArt.get(weapon).held, weapon.ranged, weapon == Weapon.HEAVY_SWORD,
            direction, heroGrip,
            attack == null ? null : attack.direction, game.heroAttackTime, duration, game.heroAttackReleased);
    }

    private void drawProjectiles(GameSession game) {
        for (Projectile shot : game.projectiles) {
            if (shot.art == ProjectileArt.MAGIC) {
                float size = 14f;
                roomBatch.draw(magicOrb, shot.x - size / 2f, shot.y - size / 2f, size, size);
            } else {
                float rotation = MathUtils.atan2(shot.velocityY, shot.velocityX) * MathUtils.radDeg;
                if (shot.owner == ShotOwner.ENEMY) roomBatch.setColor(.95f, .60f, 1f, 1f);
                weaponRenderer.drawArrow(shot.x, shot.y, rotation);
                roomBatch.setColor(1f, 1f, 1f, 1f);
            }
        }
    }

    private void drawEnemyWarning(Enemy enemy) {
        float center = enemy.cx();
        if (enemy.type == EnemyType.CROWN && enemy.attackState == EnemyAttackState.RANGED_WINDUP) {
            shapes.setColor(.64f,.16f,.98f,.54f);
            for (int ray = -GameSession.CROWN_FAN_HALF_COUNT; ray <= GameSession.CROWN_FAN_HALF_COUNT; ray++) {
                float angle = enemy.facing.angleDeg() + ray * GameSession.CROWN_FAN_STEP_DEGREES;
                shapes.rectLine(center,enemy.cy(),center+MathUtils.cosDeg(angle) * enemy.type.attackRange,
                    enemy.cy()+MathUtils.sinDeg(angle) * enemy.type.attackRange,5);
            }
        }
        if (enemy.attackState == EnemyAttackState.FLOOR_WARNING) {
            for (Vector2 mark : enemy.marks) {
                shapes.setColor(.60f,.05f,.85f,.55f);
                shapes.circle(mark.x,mark.y,Enemy.BLAST_RADIUS,40);
                shapes.setColor(1,.7f,1,.6f);
                shapes.circle(mark.x,mark.y,Enemy.BLAST_RADIUS*(1-enemy.attackTime/enemy.type.preparation),40);
            }
            return;
        }
        if (enemy.attackState == EnemyAttackState.DASH_WARNING || enemy.attackState == EnemyAttackState.DASH) {
            shapes.setColor(1,.24f,.04f,.48f);
            shapes.rectLine(center,enemy.cy(),center+enemy.facing.x*enemy.dashLength,
                enemy.cy()+enemy.facing.y*enemy.dashLength,enemy.size);
            return;
        }
        if (enemy.type.boss && !enemy.type.ranged) {
            shapes.setColor(1,.22f,.04f,.48f);
            shapes.circle(center,enemy.cy(),enemy.type.attackRange,48);
            return;
        }
        shapes.setColor(0.14f, 0.09f, 0.12f, 1f);
        shapes.ellipse(center - 32f, enemy.y - 9f, 64f, 18f);
        if (!enemy.type.ranged) {
            shapes.setColor(1f, 0.53f, 0.12f, 1f);
        } else {
            shapes.setColor(0.72f, 0.40f, 1f, 1f);
        }
        shapes.ellipse(center - 29f, enemy.y - 6f, 58f, 12f);
    }

    private void beginBlendedShapes() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
    }

    private void drawPanelText(String text, float y) {
        hudFont.draw(roomBatch, text, 0f, y, WORLD_WIDTH, com.badlogic.gdx.utils.Align.center, false);
    }

    private void drawLootLabel(String text, float x, float y) {
        hudFont.setColor(.09f, .07f, .06f, 1f);
        hudFont.draw(roomBatch, text, x, y, LABEL_WIDTH, com.badlogic.gdx.utils.Align.center, false);
        hudFont.setColor(1f, 1f, 1f, 1f);
    }

    private void drawFloorWeaponSprites(GameSession game) {
        for (FloorWeapon loot : game.floorWeapons) {
            weaponRenderer.drawFloor(weaponArt.get(loot.weapon).floor, loot.x, loot.y);
        }
    }

    private void drawLootLabels(GameSession game, boolean mobile) {
        Rectangle chest = game.room.chestBounds();
        float previousLabelX = Float.NEGATIVE_INFINITY;
        float previousLabelY = Float.NEGATIVE_INFINITY;
        for (FloorWeapon loot : game.floorWeapons) {
            float labelX = MathUtils.clamp(loot.x - LABEL_WIDTH / 2f, 0f, game.map.width - LABEL_WIDTH);
            WeaponArt art = weaponArt.get(loot.weapon);
            float halfHeight = art.floor.getHeight() * RoomTiles.TILE_SCALE / 2f;
            float labelY = loot.y + halfHeight + 4f;
            if (labelY + 2f * LABEL_HEIGHT > game.gate.y) {
                labelY = loot.y - halfHeight - 2f * LABEL_HEIGHT;
            }
            float chestTop = chest.y + chestOpenTexture.getHeight() * RoomTiles.TILE_SCALE;
            if (game.room.hasChest() && labelX < chest.x + chest.width && labelX + LABEL_WIDTH > chest.x
                && labelY < chestTop && labelY + 2f * LABEL_HEIGHT > chest.y) {
                labelX = Math.max(labelX, chest.x + chest.width / 2f);
            }
            if (Math.abs(labelX - previousLabelX) < LABEL_WIDTH
                && Math.abs(labelY - previousLabelY) < 2f * LABEL_HEIGHT) {
                labelY = Math.min(loot.y - halfHeight - 2f * LABEL_HEIGHT, previousLabelY - 2f * LABEL_HEIGHT);
            }
            drawLootLabel(loot.weapon.title, labelX, labelY + 36f);
            if (!mobile) drawLootLabel("F · обменять", labelX, labelY + 16f);
            previousLabelX = labelX;
            previousLabelY = labelY;
        }

        if (!mobile && game.showOpenChestPrompt()) {
            drawLootLabel("F · открыть", chest.x + (chest.width - LABEL_WIDTH) / 2f,
                chest.y + chest.height + 20f);
        }
    }

    private void drawProp(Texture texture, Rectangle base) {
        float width = texture.getWidth() * RoomTiles.TILE_SCALE;
        float height = texture.getHeight() * RoomTiles.TILE_SCALE;
        roomBatch.draw(texture, base.x + (base.width - width) / 2f, base.y, width, height);
    }

    Texture icon(Weapon weapon) {
        return weaponArt.get(weapon).slot;
    }

    void dispose() {
        roomBatch.dispose();
        roomTiles.dispose();
        gateClosedTexture.dispose();
        gateOpenTexture.dispose();
        crateTexture.dispose();
        chestClosedTexture.dispose();
        chestOpenTexture.dispose();
        heroIdle[0].getTexture().dispose();
        heroWalk[0][0].getTexture().dispose();
        heroArrow.dispose();
        magicOrb.dispose();
        enemyRenderer.dispose();
        column.dispose();
        for (WeaponArt art : weaponArt.values()) art.dispose();
        hudFont.dispose();
        shapes.dispose();
    }
}

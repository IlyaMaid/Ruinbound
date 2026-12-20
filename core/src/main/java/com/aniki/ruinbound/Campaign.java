package com.aniki.ruinbound;

import com.badlogic.gdx.math.Rectangle;
import com.aniki.ruinbound.GameSession.EnemyType;
import com.aniki.ruinbound.GameSession.Weapon;
import static com.aniki.ruinbound.GameSession.EnemyType.*;
import static com.aniki.ruinbound.GameSession.Weapon.*;

final class Campaign {
    enum Region {
        RUINS("Лесные руины"),
        CRYPT("Заражённый склеп"),
        CASTLE("Замок");

        final String title;

        Region(String title) {
            this.title = title;
        }
    }

    static final class Spawn {
        final EnemyType type;
        final Weapon drop;
        final int x, y;

        Spawn(EnemyType type, int x, int y) {
            this(type, x, y, type == STONE_GUARD ? HEAVY_SWORD : null);
        }

        Spawn(EnemyType type, int x, int y, Weapon drop) {
            this.type = type;
            this.drop = drop;
            this.x = x;
            this.y = y;
        }
    }

    static final class Map {
        final Region region;
        final int width, height, startX, startY, exitX;
        final Weapon reward;
        final Rectangle[] cover;
        final Spawn[] spawns;

        Map(Region region, int width, int height, int startX, int startY, int exitX,
            Weapon reward, Rectangle[] cover, Spawn... spawns) {
            this.region = region;
            this.width = width;
            this.height = height;
            this.startX = startX;
            this.startY = startY;
            this.exitX = exitX;
            this.reward = reward;
            this.cover = cover;
            this.spawns = spawns;
        }
    }

    static final class Column extends Rectangle {
        Column(int x, int y) { super(x, y, 48, 48); }
    }

    private static Rectangle[] columns(int... xy) {
        Rectangle[] result = new Rectangle[xy.length / 2];
        for (int i = 0; i < result.length; i++) result[i] = new Column(xy[2*i], xy[2*i+1]);
        return result;
    }

    private static Rectangle[] crates(int... xy) {
        Rectangle[] result = new Rectangle[xy.length / 2];
        for (int i = 0; i < result.length; i++) result[i] = new Rectangle(xy[2*i], xy[2*i+1], 48, 48);
        return result;
    }

    static final Map[] ROOMS = {
        new Map(Region.RUINS, 640,480, 300,220,320, REINFORCED_BOW, crates(418,280),
            new Spawn(STONE_GUARD,500,320), new Spawn(RUNE_ARCHER,116,176)),
        new Map(Region.RUINS, 640,480, 300,220,320, FOREST_SPEAR, crates(172,262),
            new Spawn(STONE_GUARD,390,320), new Spawn(STONE_GUARD,112,318), new Spawn(RUNE_ARCHER,495,174,HUNTER_BOW)),
        new Map(Region.RUINS, 960,736, 460,96,480, HUNTER_BOW,
            columns(280,220, 632,220, 280,464, 632,464),
            new Spawn(STONE_GUARD,170,260), new Spawn(RUNE_ARCHER,740,260), new Spawn(STONE_GUARD,462,560)),
        new Map(Region.RUINS, 768,608, 364,96,384, null, crates(156,280,564,280),
            new Spawn(GOLEM,352,320)),
        new Map(Region.CRYPT, 768,608, 364,96,384, CLEAVER, crates(180,240,540,240),
            new Spawn(ZOMBIE,180,414), new Spawn(RUNNER,370,370), new Spawn(ZOMBIE,550,414)),
        new Map(Region.CRYPT, 896,672, 428,96,448, CROSSBOW,
            crates(246,256,294,256,342,256,506,256,554,256,602,256),
            new Spawn(ZOMBIE,110,332), new Spawn(RUNNER,430,480,CLEAVER), new Spawn(ZOMBIE,730,332)),
        new Map(Region.CRYPT, 832,736, 396,96,416, CLEAVER,
            columns(220,204,564,204,220,470,564,470),
            new Spawn(ZOMBIE,122,300), new Spawn(RUNNER,640,300), new Spawn(ZOMBIE,316,544),
            new Spawn(RUNNER,492,544)),
        new Map(Region.CRYPT, 768,672, 364,96,384, null, crates(),
            new Spawn(GIANT,352,320)),
        new Map(Region.CASTLE, 832,608, 396,96,416, SABRE,
            crates(244,224,540,224),
            new Spawn(KNIGHT,180,360), new Spawn(MAGE,400,410), new Spawn(KNIGHT,618,360)),
        new Map(Region.CASTLE, 896,736, 428,96,448, STAFF,
            columns(230,206,618,206,230,450,618,450),
            new Spawn(MAGE,150,360), new Spawn(KNIGHT,430,284,SABRE), new Spawn(MAGE,712,360)),
        new Map(Region.CASTLE, 960,736, 460,96,480, SABRE,
            crates(236,294,284,294,332,294,580,294,628,294,676,294),
            new Spawn(KNIGHT,164,258), new Spawn(KNIGHT,760,258),
            new Spawn(MAGE,350,504), new Spawn(MAGE,580,504,STAFF)),
        new Map(Region.CASTLE, 832,672, 396,96,416, null, columns(140,310,644,310),
            new Spawn(CROWN,384,320)),
    };
}

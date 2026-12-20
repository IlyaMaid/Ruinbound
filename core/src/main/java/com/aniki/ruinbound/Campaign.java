package com.aniki.ruinbound;

import static com.aniki.ruinbound.EnemyType.*;
import static com.aniki.ruinbound.RoomDefinition.Region.*;
import static com.aniki.ruinbound.RoomObstacle.columns;
import static com.aniki.ruinbound.RoomObstacle.crates;
import static com.aniki.ruinbound.Weapon.*;

final class Campaign {
    // Room id, region, width, height, hero x/y, exit x, reward, cover, then enemy spawns.
    static final RoomDefinition[] ROOMS = {
        new RoomDefinition(1, RUINS, 640, 480, 300, 220, 320, REINFORCED_BOW,
            crates(418, 280),
            new EnemySpawn(STONE_GUARD, 500, 320, HEAVY_SWORD),
            new EnemySpawn(RUNE_ARCHER, 116, 176)),

        new RoomDefinition(2, RUINS, 640, 480, 300, 220, 320, FOREST_SPEAR,
            crates(172, 262),
            new EnemySpawn(STONE_GUARD, 390, 320),
            new EnemySpawn(STONE_GUARD, 112, 318),
            new EnemySpawn(RUNE_ARCHER, 495, 174, HUNTER_BOW)),

        new RoomDefinition(3, RUINS, 960, 736, 460, 96, 480, HUNTER_BOW,
            columns(280, 220,  632, 220,  280, 464,  632, 464),
            new EnemySpawn(STONE_GUARD, 170, 260),
            new EnemySpawn(RUNE_ARCHER, 740, 260),
            new EnemySpawn(STONE_GUARD, 462, 560, HEAVY_SWORD)),

        new RoomDefinition(4, RUINS, 768, 608, 364, 96, 384, null,
            crates(156, 280,  564, 280),
            new EnemySpawn(GOLEM, 352, 320)),

        new RoomDefinition(5, CRYPT, 768, 608, 364, 96, 384, CLEAVER,
            crates(180, 240,  540, 240),
            new EnemySpawn(ZOMBIE, 180, 414),
            new EnemySpawn(RUNNER, 370, 370),
            new EnemySpawn(ZOMBIE, 550, 414)),

        new RoomDefinition(6, CRYPT, 896, 672, 428, 96, 448, CROSSBOW,
            crates(246, 256,  294, 256,  342, 256,  506, 256,  554, 256,  602, 256),
            new EnemySpawn(ZOMBIE, 110, 332),
            new EnemySpawn(RUNNER, 430, 480, CLEAVER),
            new EnemySpawn(ZOMBIE, 730, 332)),

        new RoomDefinition(7, CRYPT, 832, 736, 396, 96, 416, CLEAVER,
            columns(220, 204,  564, 204,  220, 470,  564, 470),
            new EnemySpawn(ZOMBIE, 122, 300),
            new EnemySpawn(RUNNER, 640, 300),
            new EnemySpawn(ZOMBIE, 316, 544),
            new EnemySpawn(RUNNER, 492, 544)),

        new RoomDefinition(8, CRYPT, 768, 672, 364, 96, 384, null,
            crates(),
            new EnemySpawn(GIANT, 352, 320)),

        new RoomDefinition(9, CASTLE, 832, 608, 396, 96, 416, SABRE,
            crates(244, 224,  540, 224),
            new EnemySpawn(KNIGHT, 180, 360),
            new EnemySpawn(MAGE, 400, 410),
            new EnemySpawn(KNIGHT, 618, 360)),

        new RoomDefinition(10, CASTLE, 896, 736, 428, 96, 448, STAFF,
            columns(230, 206,  618, 206,  230, 450,  618, 450),
            new EnemySpawn(MAGE, 150, 360),
            new EnemySpawn(KNIGHT, 430, 284, SABRE),
            new EnemySpawn(MAGE, 712, 360)),

        new RoomDefinition(11, CASTLE, 960, 736, 460, 96, 480, SABRE,
            crates(236, 294,  284, 294,  332, 294,  580, 294,  628, 294,  676, 294),
            new EnemySpawn(KNIGHT, 164, 258),
            new EnemySpawn(KNIGHT, 760, 258),
            new EnemySpawn(MAGE, 350, 504),
            new EnemySpawn(MAGE, 580, 504, STAFF)),

        new RoomDefinition(12, CASTLE, 832, 672, 396, 96, 416, null,
            columns(140, 310,  644, 310),
            new EnemySpawn(CROWN, 384, 320)),
    };
}

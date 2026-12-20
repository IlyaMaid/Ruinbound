package com.aniki.ruinbound;

final class RoomDefinition {
    enum Region {
        RUINS("Лесные руины"),
        CRYPT("Заражённый склеп"),
        CASTLE("Замок");

        final String title;

        Region(String title) {
            this.title = title;
        }
    }

    final int id;
    final Region region;
    final int width, height;
    final int startX, startY;
    final int exitX;
    final Weapon reward;
    final RoomObstacle[] cover;
    final EnemySpawn[] spawns;

    RoomDefinition(int id, Region region, int width, int height, int startX, int startY, int exitX,
                   Weapon reward, RoomObstacle[] cover, EnemySpawn... spawns) {
        this.id = id;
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

package com.aniki.ruinbound;

final class EnemySpawn {
    final EnemyType type;
    final Weapon drop;
    final int x, y;

    EnemySpawn(EnemyType type, int x, int y) {
        this(type, x, y, type == EnemyType.STONE_GUARD ? Weapon.HEAVY_SWORD : null);
    }

    EnemySpawn(EnemyType type, int x, int y, Weapon drop) {
        this.type = type;
        this.drop = drop;
        this.x = x;
        this.y = y;
    }
}

package com.aniki.ruinbound;


final class TestEnemies {
    private TestEnemies() {
    }

    static Enemy at(EnemyType type, int x, int y) {
        Enemy enemy = new Enemy(new EnemySpawn(type, x, y));
        enemy.x = x;
        enemy.y = y;
        enemy.hp = type.health;
        enemy.attackState = EnemyAttackState.READY;
        return enemy;
    }
}

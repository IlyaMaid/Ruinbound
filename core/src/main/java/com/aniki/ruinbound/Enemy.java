package com.aniki.ruinbound;

import com.badlogic.gdx.math.Vector2;

class Enemy {
    static final float ENEMY_SIZE = 32f;
    static final float BLAST_RADIUS = 54;
    final Vector2[] marks = {new Vector2(), new Vector2(), new Vector2()};
    final float size;
    boolean alternate;
    float dashLength, dashStartLength, retreatTime;
    float walkTime;
    EnemyAttackState resolvedAttack;

    float cx() { return x + size / 2; }
    float cy() { return y + size / 2; }

    boolean warning() {
        return attackState != EnemyAttackState.READY && attackState != EnemyAttackState.RECOVERY;
    }
    final EnemyType type;
    final Weapon drop;
    final float spawnX;
    final float spawnY;
    final Vector2 facing = new Vector2(0f, -1f);
    float x;
    float y;
    int hp;
    EnemyAttackState attackState;
    float attackTime;

    Enemy(Campaign.Spawn spawn) {
        this.drop = spawn.drop;
        EnemyType type = spawn.type;
        float spawnX = spawn.x, spawnY = spawn.y;
        this.type = type;
        size = type.boss ? 64 : ENEMY_SIZE;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
    }
}

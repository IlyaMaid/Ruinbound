package com.aniki.ruinbound;

enum EnemyType {
    STONE_GUARD("Каменный страж",3,110,160,68,.5f,1,false,false),
    RUNE_ARCHER("Рунный стрелок",3,110,160,135,.5f,1,true,false),
    GOLEM("Древний голем",18,90,800,102,.83f,1.35f,false,true),
    ZOMBIE("Зомби",4,75,275,60,.62f,.95f,false,false),
    RUNNER("Быстрый зомби",3,148,280,54,.36f,.81f,false,false),
    GIANT("Сшитый гигант",26,104,880,126,.95f,1.52f,false,true),
    KNIGHT("Рыцарь",6,115,300,76,.58f,.91f,false,false),
    MAGE("Маг",4,90,360,232,.64f,1.1f,true,false),
    CROWN("Коронованный маг",32,88,920,325,1.25f,1.55f,true,true);

    final String title;
    final int health;
    final float speed, detection, attackRange, preparation, recovery;
    final boolean ranged, boss;

    EnemyType(String title, int hp, float speed, float detection, float reach, float preparation,
              float recovery, boolean ranged, boolean boss) {
        this.title = title;
        health = hp;
        this.speed = speed;
        this.detection = detection;
        attackRange = reach;
        this.preparation = preparation;
        this.recovery = recovery;
        this.ranged = ranged;
        this.boss = boss;
    }
}

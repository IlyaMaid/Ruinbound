package com.aniki.ruinbound;

enum Weapon {
    // Damage, windup, recovery, reach/aim range, melee half-width, art and HUD name.
    SWORD(1,.10f,.18f,52,24,"sword","Меч"),
    BOW(1,.12f,.16f,300,0,"bow","Лук"),
    HEAVY_SWORD(2,.10f,.18f,52,24,"heavy-sword","Тяжёлый меч"),
    REINFORCED_BOW(2,.12f,.16f,300,0,"reinforced-bow","Усиленный лук"),
    FOREST_SPEAR(2,.12f,.21f,98,18,"spear","Лесное копьё"),
    HUNTER_BOW(2,.065f,.13f,340,0,"hunter","Охотничий лук"),
    CLEAVER(3,.19f,.32f,58,50,"cleaver","Могильный тесак"),
    CROSSBOW(5,.24f,.68f,390,0,"crossbow","Арбалет"),
    SABRE(4,.10f,.22f,78,32,"sabre","Клинок рыцаря"),
    STAFF(2,.18f,.31f,355,0,"staff","Рунный посох");

    final boolean ranged;
    final int damage, labelRow;
    final float windup, recovery, reach, halfWidth;
    final String spriteName, title;

    Weapon(int damage, float windup, float recovery, float reach, float halfWidth, String art, String title) {
        ranged = halfWidth == 0;
        this.damage = damage;
        this.windup = windup;
        this.recovery = recovery;
        this.reach = reach;
        this.halfWidth = halfWidth;
        labelRow = ordinal();
        spriteName = art;
        this.title = title;
    }
}

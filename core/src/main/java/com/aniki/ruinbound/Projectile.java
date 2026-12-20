package com.aniki.ruinbound;

class Projectile {
    private static final float PROJECTILE_SPEED = 360f;

    // All five spheres from one cast share this flag.
    static class Volley {
        boolean hitHero;
    }

    Volley volley;
    final ShotOwner owner;
    final ProjectileArt art;
    final int damage;
    final float velocityX;
    final float velocityY;
    float x;
    float y;

    Projectile(ShotOwner owner, ProjectileArt art, float x, float y, float directionX, float directionY,
               int damage) {
        this.owner = owner;
        this.art = art;
        this.damage = damage;
        this.x = x;
        this.y = y;
        velocityX = directionX * PROJECTILE_SPEED;
        velocityY = directionY * PROJECTILE_SPEED;
    }
}

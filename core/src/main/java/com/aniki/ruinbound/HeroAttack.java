package com.aniki.ruinbound;

import com.badlogic.gdx.math.Vector2;

class HeroAttack {
    final Weapon weapon;
    final Vector2 direction;

    HeroAttack(Weapon weapon, float directionX, float directionY) {
        this.weapon = weapon;
        direction = new Vector2(directionX, directionY);
    }

    float windup() {
        return weapon.windup;
    }

    float recovery() {
        return weapon.recovery;
    }
}

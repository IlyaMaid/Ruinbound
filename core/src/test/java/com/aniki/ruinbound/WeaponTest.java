package com.aniki.ruinbound;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class WeaponTest {
    @ParameterizedTest
    @CsvSource({
        // Weapon, damage, reach, half-width, ranged
        "SWORD,          1,  52, 24, false",
        "BOW,            1, 300,  0, true",
        "HEAVY_SWORD,    2,  52, 24, false",
        "REINFORCED_BOW, 2, 300,  0, true",
        "FOREST_SPEAR,   2,  98, 18, false",
        "HUNTER_BOW,     2, 340,  0, true",
        "CLEAVER,        3,  58, 50, false",
        "CROSSBOW,       5, 390,  0, true",
        "SABRE,          4,  78, 32, false",
        "STAFF,          2, 355,  0, true"
    })
    void attackProfile(Weapon weapon, int damage, float reach, float halfWidth, boolean ranged) {
        assertEquals(damage, weapon.damage);
        assertEquals(reach, weapon.reach);
        assertEquals(halfWidth, weapon.halfWidth);
        assertEquals(ranged, weapon.ranged);
    }

    @ParameterizedTest
    @EnumSource(Weapon.class)
    void attackHasWindupAndRecovery(Weapon weapon) {
        assertTrue(weapon.windup > 0);
        assertTrue(weapon.recovery > 0);
    }

    @Test
    void crossbowTradesFireRateForDamage() {
        assertTrue(Weapon.CROSSBOW.damage > Weapon.HUNTER_BOW.damage);
        assertTrue(Weapon.CROSSBOW.recovery > Weapon.HUNTER_BOW.recovery);
        assertTrue(Weapon.CROSSBOW.windup > Weapon.HUNTER_BOW.windup);
    }
}

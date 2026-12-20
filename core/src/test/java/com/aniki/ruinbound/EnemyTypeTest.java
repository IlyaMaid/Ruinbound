package com.aniki.ruinbound;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class EnemyTypeTest {
    @ParameterizedTest
    @CsvSource({
        // Type, health, speed, attack range, ranged, boss
        "STONE_GUARD,  3, 110,  68, false, false",
        "RUNE_ARCHER,  3, 110, 135, true,  false",
        "GOLEM,       18,  90, 102, false, true",
        "ZOMBIE,       4,  75,  60, false, false",
        "RUNNER,       3, 148,  54, false, false",
        "GIANT,       26, 104, 126, false, true",
        "KNIGHT,       6, 115,  76, false, false",
        "MAGE,         4,  90, 232, true,  false",
        "CROWN,       32,  88, 325, true,  true"
    })
    void enemyProfile(EnemyType type, int health, float speed, float range, boolean ranged, boolean boss) {
        assertEquals(health, type.health);
        assertEquals(speed, type.speed);
        assertEquals(range, type.attackRange);
        assertEquals(ranged, type.ranged);
        assertEquals(boss, type.boss);
    }

    @ParameterizedTest
    @EnumSource(EnemyType.class)
    void detectsTargetsThroughoutAttackRange(EnemyType type) {
        assertTrue(type.detection >= type.attackRange);
    }
}

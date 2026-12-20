package com.aniki.ruinbound;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CampaignTest {
    @Test
    void twelveRoomsFollowRegionOrder() {
        assertEquals(12, Campaign.ROOMS.length);
        RoomDefinition.Region[] regions = {
            RoomDefinition.Region.RUINS, RoomDefinition.Region.CRYPT, RoomDefinition.Region.CASTLE
        };
        for (int i = 0; i < Campaign.ROOMS.length; i++) {
            RoomDefinition room = Campaign.ROOMS[i];
            assertEquals(i + 1, room.id);
            assertEquals(regions[i / 4], room.region, "Room " + room.id);
        }
    }

    @Test
    void eachRegionEndsWithExactlyOneBoss() {
        EnemyType[] bosses = {EnemyType.GOLEM, EnemyType.GIANT, EnemyType.CROWN};
        for (RoomDefinition room : Campaign.ROOMS) {
            if (room.id % 4 == 0) {
                assertEquals(1, room.spawns.length);
                assertEquals(bosses[room.id / 4 - 1], room.spawns[0].type);
                assertTrue(room.spawns[0].type.boss);
                assertNull(room.reward);
            } else {
                for (EnemySpawn spawn : room.spawns) assertFalse(spawn.type.boss, "Room " + room.id);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({
        "1,  REINFORCED_BOW, STONE_GUARD RUNE_ARCHER",
        "2,  FOREST_SPEAR,   STONE_GUARD STONE_GUARD RUNE_ARCHER",
        "3,  HUNTER_BOW,     STONE_GUARD RUNE_ARCHER STONE_GUARD",
        "5,  CLEAVER,        ZOMBIE RUNNER ZOMBIE",
        "6,  CROSSBOW,       ZOMBIE RUNNER ZOMBIE",
        "7,  CLEAVER,        ZOMBIE RUNNER ZOMBIE RUNNER",
        "9,  SABRE,          KNIGHT MAGE KNIGHT",
        "10, STAFF,          MAGE KNIGHT MAGE",
        "11, SABRE,          KNIGHT KNIGHT MAGE MAGE"
    })
    void rewardAndEnemyRoster(int number, Weapon reward, String roster) {
        RoomDefinition room = Campaign.ROOMS[number - 1];
        assertEquals(reward, room.reward);
        String[] types = roster.split(" ");
        assertEquals(types.length, room.spawns.length);
        for (int i = 0; i < types.length; i++) {
            assertEquals(EnemyType.valueOf(types[i]), room.spawns[i].type);
        }
    }

    @ParameterizedTest
    @CsvSource({"1, 0, HEAVY_SWORD", "2, 2, HUNTER_BOW", "3, 2, HEAVY_SWORD",
        "6, 1, CLEAVER", "10, 1, SABRE", "11, 3, STAFF"})
    void enemiesCarryExpectedDrops(int number, int index, Weapon drop) {
        assertEquals(drop, Campaign.ROOMS[number - 1].spawns[index].drop);
    }

    @Test
    void atMostOneEnemyDropPerRoom() {
        int totalDrops = 0;
        for (RoomDefinition room : Campaign.ROOMS) {
            int drops = 0;
            for (EnemySpawn spawn : room.spawns) {
                if (spawn.drop != null) drops++;
            }
            assertTrue(drops <= 1, "Room " + room.id);
            totalDrops += drops;
        }
        assertEquals(6, totalDrops);
    }
}

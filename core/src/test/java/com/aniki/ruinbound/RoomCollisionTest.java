package com.aniki.ruinbound;

import com.badlogic.gdx.math.Rectangle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class RoomCollisionTest {
    private static final float SIZE = GameSession.SQUARE_SIZE;
    private final RoomGeometry geometry = new RoomGeometry(Campaign.ROOMS[0]);
    private final Room room = new Room(geometry.floor, geometry.gate, true);
    private final RoomCollision collision = new RoomCollision(geometry);

    @Test
    void wallsStopLargeStepsInAllDirections() {
        assertEquals(64, collision.moveX(room, 300, 220, -900, SIZE));
        assertEquals(536, collision.moveX(room, 300, 220, 900, SIZE));
        assertEquals(64, collision.moveY(room, 100, 220, -900, SIZE));
        assertEquals(376, collision.moveY(room, 100, 220, 900, SIZE));
    }

    @Test
    void crateStopsMovementFromEitherSideButAllowsSlidingAlongEdge() {
        Rectangle crate = Campaign.ROOMS[0].cover[0];
        assertEquals(crate.x - SIZE, collision.moveX(room, 300, crate.y, 240, SIZE));
        assertEquals(crate.x + crate.width, collision.moveX(room, 500, crate.y, -240, SIZE));
        assertEquals(crate.y - SIZE, collision.moveY(room, crate.x, 100, 240, SIZE));
        assertEquals(crate.y + crate.height, collision.moveY(room, crate.x, 350, -240, SIZE));
        assertEquals(500, collision.moveX(room, 300, crate.y - SIZE, 200, SIZE));
    }

    @Test
    void gateBlocksMovementAndShotsUntilClear() {
        assertEquals(376, collision.moveY(room, 300, 350, 90, SIZE));
        assertTrue(collision.firstObstacleHit(room, 320, 360, 0, 120, 3) < 1);
        room.markCleared();
        assertEquals(440, collision.moveY(room, 300, 350, 90, SIZE));
        assertEquals(Float.POSITIVE_INFINITY, collision.firstObstacleHit(room, 320, 360, 0, 120, 3));
    }

    @Test
    void projectileHitsPaddedCrateBeforeWall() {
        assertEquals((418 - 3 - 300) / 400f, collision.firstObstacleHit(room, 300, 300, 400, 0, 3));
    }

    @ParameterizedTest
    @CsvSource({
        // Start, displacement, padding, first contact fraction
        " 0, 15,  40,   0, 0, 0.25",
        "30, 15, -20,   0, 0, 0.5",
        "15, 30,   0, -20, 0, 0.5",
        " 0,  0,  10,  10, 0, 1",
        "15, 15,   0,   0, 0, 0",
        " 0,  8,  20,   0, 2, 0.4"
    })
    void segmentContact(float x, float y, float dx, float dy, float padding, float fraction) {
        Rectangle target = new Rectangle(10, 10, 10, 10);
        assertEquals(fraction, RoomCollision.segmentHitFraction(target, x, y, dx, dy, padding), .00001f);
    }

    @ParameterizedTest
    @CsvSource({"0, 0, 0, 40", "0, 8, 20, 0", "0, 15, 9, 0", "0, 0, 40, 10", "15, 21, 0, 0"})
    void segmentMiss(float x, float y, float dx, float dy) {
        Rectangle target = new Rectangle(10, 10, 10, 10);
        assertEquals(Float.POSITIVE_INFINITY, RoomCollision.segmentHitFraction(target, x, y, dx, dy, 0));
    }
}

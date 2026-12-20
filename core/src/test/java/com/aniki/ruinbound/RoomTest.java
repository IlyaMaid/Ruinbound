package com.aniki.ruinbound;

import com.badlogic.gdx.math.Rectangle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {
    private final Rectangle floor = new Rectangle(48, 48, 544, 384);
    private final Rectangle gate = new Rectangle(284, 416, 72, 16);
    private final Room room = new Room(floor, gate, true);

    @Test
    void fightingBlocksGateAndChest() {
        assertFalse(room.isGateOpen());
        assertTrue(room.isSolidObstacle(gate));
        assertFalse(room.hasChest());
        assertFalse(room.openChest());
    }

    @Test
    void clearingOpensOnlyTheGate() {
        room.markCleared();
        assertTrue(room.isGateOpen());
        assertFalse(room.isSolidObstacle(gate));
        assertTrue(room.isSolidObstacle(new Rectangle(64, 64, 48, 48)));
    }

    @Test
    void clearedRewardRoomAllowsOnlyOneOpening() {
        room.markCleared();
        assertTrue(room.hasChest());
        assertTrue(room.canOpenChest());
        assertTrue(room.openChest());
        room.markCleared();
        assertTrue(room.isChestOpen());
        assertFalse(room.canOpenChest());
        assertFalse(room.openChest());
    }

    @Test
    void clearingWithoutRewardNeverCreatesChest() {
        Room bossRoom = new Room(floor, gate, false);
        bossRoom.markCleared();
        assertTrue(bossRoom.isGateOpen());
        assertFalse(bossRoom.hasChest());
        assertFalse(bossRoom.openChest());
    }

    @Test
    void restartReplacesClearedRoomWithFreshState() {
        GameSession game = new GameSession();
        Room previous = game.room;
        previous.markCleared();
        assertTrue(previous.openChest());
        FrameCommands restart = new FrameCommands();
        restart.restart = true;
        game.update(restart, 0);
        assertNotSame(previous, game.room);
        assertFalse(game.room.isGateOpen());
        assertFalse(game.room.hasChest());
        assertFalse(game.room.isChestOpen());
    }
}

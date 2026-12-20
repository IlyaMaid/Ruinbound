package com.aniki.ruinbound;

import com.badlogic.gdx.math.Rectangle;

import java.util.Arrays;

final class RoomGeometry {
    private static final float ROOM_MARGIN = 48f;
    private static final float WALL_THICKNESS = 16f;
    private static final float GATE_WIDTH = 72f;

    final Rectangle floor;
    final Rectangle leftWall;
    final Rectangle rightWall;
    final Rectangle bottomWall;
    final Rectangle upperLeftWall;
    final Rectangle upperRightWall;
    final Rectangle gate;
    final Rectangle[] obstacles;
    final float worldHeight;

    RoomGeometry(RoomDefinition room) {
        float margin = ROOM_MARGIN;
        float thickness = WALL_THICKNESS;
        worldHeight = room.height;
        floor = new Rectangle(margin, margin, room.width - 2 * margin, room.height - 2 * margin);
        leftWall = new Rectangle(margin, margin, thickness, floor.height);
        rightWall = new Rectangle(room.width - margin - thickness, margin, thickness, floor.height);
        bottomWall = new Rectangle(margin + thickness, margin, floor.width - 2 * thickness, thickness);

        float top = room.height - margin - thickness;
        gate = new Rectangle(room.exitX - GATE_WIDTH / 2, top, GATE_WIDTH, thickness);
        upperLeftWall = new Rectangle(margin + thickness, top, gate.x - margin - thickness, thickness);
        float gateEnd = gate.x + gate.width;
        upperRightWall = new Rectangle(gateEnd, top, rightWall.x - gateEnd, thickness);

        // Room identifies the gate by reference when deciding whether it blocks movement.
        Rectangle[] walls = {leftWall, rightWall, bottomWall, upperLeftWall, upperRightWall, gate};
        obstacles = Arrays.copyOf(walls, walls.length + room.cover.length);
        System.arraycopy(room.cover, 0, obstacles, walls.length, room.cover.length);
    }
}

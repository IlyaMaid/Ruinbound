package com.aniki.ruinbound;

import com.badlogic.gdx.math.Rectangle;

final class RoomObstacle extends Rectangle {
    enum Kind { CRATE, COLUMN }

    final Kind kind;

    private RoomObstacle(Kind kind, int x, int y) {
        super(x, y, 48, 48);
        this.kind = kind;
    }

    static RoomObstacle[] crates(int... coordinates) {
        return place(Kind.CRATE, coordinates);
    }

    static RoomObstacle[] columns(int... coordinates) {
        return place(Kind.COLUMN, coordinates);
    }

    private static RoomObstacle[] place(Kind kind, int[] coordinates) {
        if (coordinates.length % 2 != 0) throw new IllegalArgumentException("Expected x/y pairs");
        RoomObstacle[] obstacles = new RoomObstacle[coordinates.length / 2];
        for (int i = 0; i < obstacles.length; i++) {
            obstacles[i] = new RoomObstacle(kind, coordinates[2 * i], coordinates[2 * i + 1]);
        }
        return obstacles;
    }
}

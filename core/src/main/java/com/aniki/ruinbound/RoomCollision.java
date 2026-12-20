package com.aniki.ruinbound;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

final class RoomCollision {
    private final RoomGeometry geometry;

    RoomCollision(RoomGeometry geometry) {
        this.geometry = geometry;
    }

    float firstObstacleHit(Room room, float x, float y, float dx, float dy, float padding) {
        float nearest = Float.POSITIVE_INFINITY;
        for (Rectangle obstacle : geometry.obstacles) {
            if (!room.isSolidObstacle(obstacle)) continue;
            nearest = Math.min(nearest, segmentHitFraction(obstacle, x, y, dx, dy, padding));
        }
        return nearest;
    }

    // Clip the segment interval [0, 1] against the rectangle, enlarged by the shot's half-size.
    static float segmentHitFraction(Rectangle rect, float startX, float startY, float dx, float dy, float padding) {
        float minX = rect.x - padding;
        float maxX = rect.x + rect.width + padding;
        float minY = rect.y - padding;
        float maxY = rect.y + rect.height + padding;
        float enter = 0f;
        float exit = 1f;
        if (dx == 0f) {
            if (startX < minX || startX > maxX) return Float.POSITIVE_INFINITY;
        } else {
            float a = (minX - startX) / dx;
            float b = (maxX - startX) / dx;
            enter = Math.max(enter, Math.min(a, b));
            exit = Math.min(exit, Math.max(a, b));
        }
        if (dy == 0f) {
            if (startY < minY || startY > maxY) return Float.POSITIVE_INFINITY;
        } else {
            float a = (minY - startY) / dy;
            float b = (maxY - startY) / dy;
            enter = Math.max(enter, Math.min(a, b));
            exit = Math.min(exit, Math.max(a, b));
        }
        return enter <= exit ? enter : Float.POSITIVE_INFINITY;
    }

    float moveX(Room room, float x, float y, float dx, float size) {
        float target = clampToRoomX(x + dx, size);
        if (dx == 0f) return target;

        for (Rectangle obstacle : geometry.obstacles) {
            if (!room.isSolidObstacle(obstacle) || y >= obstacle.y + obstacle.height || y + size <= obstacle.y) continue;
            if (dx > 0f && x + size <= obstacle.x) target = Math.min(target, obstacle.x - size);
            if (dx < 0f && x >= obstacle.x + obstacle.width) target = Math.max(target, obstacle.x + obstacle.width);
        }
        return target;
    }

    float moveY(Room room, float x, float y, float dy, float size) {
        float target = clampToRoomY(y + dy, size);
        if (dy == 0f) return target;

        for (Rectangle obstacle : geometry.obstacles) {
            if (!room.isSolidObstacle(obstacle) || x >= obstacle.x + obstacle.width || x + size <= obstacle.x) continue;
            if (dy > 0f && y + size <= obstacle.y) target = Math.min(target, obstacle.y - size);
            if (dy < 0f && y >= obstacle.y + obstacle.height) target = Math.max(target, obstacle.y + obstacle.height);
        }
        return target;
    }

    float clampToRoomX(float x, float size) {
        Rectangle left = geometry.leftWall;
        return MathUtils.clamp(x, left.x + left.width, geometry.rightWall.x - size);
    }

    float clampToRoomY(float y, float size) {
        Rectangle bottom = geometry.bottomWall;
        return MathUtils.clamp(y, bottom.y + bottom.height, geometry.worldHeight - size);
    }
}

package com.aniki.ruinbound;

import com.badlogic.gdx.math.Vector2;

final class HeroPose {
    static final int FRAME_WIDTH = 28;
    static final int FRAME_HEIGHT = 32;
    static final int DIRECTION_COUNT = 4;
    static final int SOLE_PADDING = 3;
    private static final int PIXEL_SCALE = 2;

    // Positions in the idle frame, measured from its upper-left corner.
    private static final float[] HAND_X = {21.5f, 8.5f, 19.5f, 21.5f};
    private static final float[] HAND_Y = {20.5f, 21f, 21f, 21.5f};

    private HeroPose() {
    }

    static int directionIndex(Vector2 direction) {
        if (Math.abs(direction.x) > Math.abs(direction.y)) return direction.x < 0f ? 1 : 2;
        return direction.y < 0f ? 0 : 3;
    }

    static void locateGrip(Vector2 grip, float feetX, float feetY, int frameWidth, int frameHeight,
                           int direction, int walkFrame) {
        float frameLeft = feetX - frameWidth * PIXEL_SCALE / 2f;
        float frameBottom = feetY - SOLE_PADDING * PIXEL_SCALE;
        float handLift = walkFrame >= 0 && walkFrame % 2 == 1 ? 1f : 0f;
        grip.set(frameLeft + HAND_X[direction] * PIXEL_SCALE,
            frameBottom + (frameHeight - HAND_Y[direction] + handLift) * PIXEL_SCALE);
    }
}

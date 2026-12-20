package com.aniki.ruinbound;

import com.badlogic.gdx.math.Rectangle;

final class Room {
    private static final float CHEST_WIDTH = 36f;
    private static final float CHEST_HEIGHT = 24f;

    private enum State {
        FIGHTING, CLEARED, CHEST_OPEN
    }

    private final boolean reward;
    private final Rectangle gate;
    private final Rectangle chest;
    private State state = State.FIGHTING;

    Room(Rectangle floor, Rectangle gate, boolean reward) {
        this.reward = reward;
        this.gate = gate;
        chest = new Rectangle(floor.x + (floor.width - CHEST_WIDTH) / 2f,
            floor.y + (floor.height - CHEST_HEIGHT) / 2f, CHEST_WIDTH, CHEST_HEIGHT);
    }

    void markCleared() {
        if (state == State.FIGHTING) state = State.CLEARED;
    }

    boolean isGateOpen() {
        return state != State.FIGHTING;
    }

    boolean isSolidObstacle(Rectangle obstacle) {
        return obstacle != gate || !isGateOpen();
    }

    boolean hasChest() {
        return reward && state != State.FIGHTING;
    }

    Rectangle chestBounds() {
        return chest;
    }

    boolean canOpenChest() {
        return reward && state == State.CLEARED;
    }

    boolean isChestOpen() {
        return state == State.CHEST_OPEN;
    }

    boolean openChest() {
        if (!canOpenChest()) return false;
        state = State.CHEST_OPEN;
        return true;
    }
}

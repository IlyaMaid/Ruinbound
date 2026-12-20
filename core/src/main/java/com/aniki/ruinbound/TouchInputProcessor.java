package com.aniki.ruinbound;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;

final class TouchInputProcessor extends InputAdapter {
    private final TouchLayout layout;
    private final FrameCommands commands = new FrameCommands();
    private final Vector2 point = new Vector2();
    private final Vector2 movement = new Vector2();
    private int movePointer = -1, attackPointer = -1;
    private int selected = -1;
    private boolean pressed, interact, togglePause, retry;
    private boolean paused, finished, canInteract;

    TouchInputProcessor(TouchLayout layout) {
        this.layout = layout;
    }

    void setState(boolean paused, boolean finished, boolean canInteract) {
        this.paused = paused;
        this.finished = finished;
        this.canInteract = canInteract;
        if (paused || finished) reset();
    }

    Vector2 movement() {
        return movement;
    }

    boolean attackHeld() {
        return attackPointer >= 0;
    }

    FrameCommands read() {
        commands.movement.set(movement);
        // A quick tap can start and end between two frames.
        commands.autoAttack = pressed || attackHeld();
        commands.selectedSlot = selected;
        commands.interact = interact;
        commands.pause = togglePause;
        commands.restart = retry;
        clearActions();
        return commands;
    }

    private void clearActions() {
        selected = -1;
        pressed = interact = togglePause = retry = false;
    }

    void reset() {
        movePointer = attackPointer = -1;
        movement.setZero();
        clearActions();
    }

    @Override public boolean keyDown(int key) {
        if (key != Input.Keys.BACK && key != Input.Keys.ESCAPE) return false;
        reset();
        togglePause = true;
        return true;
    }

    @Override public boolean touchDown(int x, int y, int pointer, int button) {
        layout.viewport.unproject(point.set(x, y));
        if ((paused || finished) && layout.restart.contains(point)) {
            reset();
            retry = true;
        } else if (!finished && layout.pause.contains(point)) {
            reset();
            togglePause = true;
        } else if (paused || finished) return false;
        else if (movePointer < 0 && layout.stick.contains(point)) {
            movePointer = pointer;
            updateMovement();
        } else if (attackPointer < 0 && layout.attack.contains(point)) {
            attackPointer = pointer;
            pressed = true;
        } else if (layout.slots[0].contains(point)) selected = 0;
        else if (layout.slots[1].contains(point)) selected = 1;
        else if (canInteract && layout.use.contains(point)) interact = true;
        else return false;
        return true;
    }

    private void updateMovement() {
        movement.set(point.x - layout.stick.x, point.y - layout.stick.y);
        if (movement.len2() < 36) movement.setZero();
        else movement.nor();
    }

    @Override public boolean touchDragged(int x, int y, int pointer) {
        if (pointer != movePointer) return pointer == attackPointer;
        layout.viewport.unproject(point.set(x, y));
        updateMovement();
        return true;
    }

    @Override public boolean touchUp(int x, int y, int pointer, int button) {
        if (pointer == attackPointer) attackPointer = -1;
        else if (pointer == movePointer) {
            movePointer = -1;
            movement.setZero();
        } else return false;
        return true;
    }

    @Override public boolean touchCancelled(int x, int y, int pointer, int button) {
        return touchUp(x, y, pointer, button);
    }
}

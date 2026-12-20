package com.aniki.ruinbound;

import com.badlogic.gdx.Input;

final class DesktopInput {
    private final FrameCommands commands = new FrameCommands();

    FrameCommands read(Input keyboard) {
        commands.pause = keyboard.isKeyJustPressed(Input.Keys.ESCAPE);
        commands.restart = keyboard.isKeyJustPressed(Input.Keys.R);
        commands.movement.setZero();
        if (keyboard.isKeyPressed(Input.Keys.W)) commands.movement.y += 1f;
        if (keyboard.isKeyPressed(Input.Keys.S)) commands.movement.y -= 1f;
        if (keyboard.isKeyPressed(Input.Keys.A)) commands.movement.x -= 1f;
        if (keyboard.isKeyPressed(Input.Keys.D)) commands.movement.x += 1f;
        commands.switchSlot = keyboard.isKeyJustPressed(Input.Keys.Q);
        commands.interact = keyboard.isKeyJustPressed(Input.Keys.F);
        commands.swingSword = keyboard.isKeyJustPressed(Input.Keys.E);

        commands.shotDirection.setZero();
        if (keyboard.isKeyJustPressed(Input.Keys.UP)) {
            commands.shotDirection.y = 1f;
        } else if (keyboard.isKeyJustPressed(Input.Keys.DOWN)) {
            commands.shotDirection.y = -1f;
        } else if (keyboard.isKeyJustPressed(Input.Keys.LEFT)) {
            commands.shotDirection.x = -1f;
        } else if (keyboard.isKeyJustPressed(Input.Keys.RIGHT)) {
            commands.shotDirection.x = 1f;
        }
        return commands;
    }
}

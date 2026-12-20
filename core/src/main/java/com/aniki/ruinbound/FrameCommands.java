package com.aniki.ruinbound;

import com.badlogic.gdx.math.Vector2;

final class FrameCommands {
    final Vector2 movement = new Vector2();
    final Vector2 shotDirection = new Vector2();
    int selectedSlot = -1;
    boolean autoAttack;
    boolean pause;
    boolean restart;
    boolean switchSlot;
    boolean interact;
    boolean swingSword;
}

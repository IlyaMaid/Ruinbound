package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.GdxNativesLoader;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.lang.reflect.Proxy;

/** Exercise real viewport transforms and touch events without a window or a GL context. */
public final class TouchCheck {
    private final TouchLayout layout = new TouchLayout();
    private final TouchInputProcessor input = new TouchInputProcessor(layout);

    public static void main(String[] args) {
        GdxNativesLoader.load();
        TouchCheck check = new TouchCheck();
        check.resize(2340, 1080, 0, 0, 0, 0);
        check.checkPointers();
        check.checkInteraction();
        check.checkPauseAndRestart();
        check.checkResize();
        System.out.println("Touch checks passed");
    }

    private void resize(int width, int height, int left, int right, int top, int bottom) {
        ClassLoader loader = TouchCheck.class.getClassLoader();
        Gdx.gl = (GL20) Proxy.newProxyInstance(loader, new Class<?>[]{GL20.class}, (proxy, method, args) -> null);
        Gdx.graphics = (Graphics) Proxy.newProxyInstance(loader, new Class<?>[]{Graphics.class}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "getWidth":
                case "getBackBufferWidth": return width;
                case "getHeight":
                case "getBackBufferHeight": return height;
                case "getDensity": return 3f;
                case "getSafeInsetLeft": return left;
                case "getSafeInsetRight": return right;
                case "getSafeInsetTop": return top;
                case "getSafeInsetBottom": return bottom;
                default: throw new AssertionError(method.getName());
            }
        });
        FitViewport game = new FitViewport(GameSession.WORLD_WIDTH, GameSession.WORLD_HEIGHT);
        game.update(width, height, true);
        layout.resize(width, height, game);
        input.reset();
    }

    private void checkPointers() {
        GameSession game = new GameSession();
        require(tap(layout.slots[1]), "bow slot");
        game.update(input.read(), 0);
        require(game.activeSlot == 1 && input.read().selectedSlot == -1, "one-shot slot selection");

        require(input.touchDown(350, 806, 3, 0), "move right");
        require(input.touchDown(2066, 827, 1, 0), "attack");
        require(input.touchDragged(270, 806, 1), "drag attack over joystick");
        FrameCommands frame = input.read();
        require(frame.movement.x > .99f && frame.autoAttack, "independent pointers");
        game.update(frame, 1f / 60);
        require(game.x > game.map.startX && game.heroAttack != null && game.heroAttack.direction.x < 0,
            "move right while auto-aiming at the archer on the left");
        require(input.touchDragged(270, 600, 3), "drag past stick radius");
        frame = input.read();
        require(frame.movement.y > .99f && frame.autoAttack, "attack held across frames");
        require(!input.touchCancelled(0, 0, 2, 0), "unknown pointer");
        require(input.touchCancelled(0, 0, 3, 0), "cancel stick");
        frame = input.read();
        require(frame.movement.isZero() && frame.autoAttack, "attack survives stick cancellation");
        require(input.touchUp(0, 0, 1, 0) && !input.read().autoAttack, "release attack");

        require(input.touchDown(2066, 827, 0, 0) && input.touchDown(350, 806, 1, 0), "attack first");
        require(input.read().autoAttack && input.touchCancelled(0, 0, 0, 0), "cancel attack");
        frame = input.read();
        require(!frame.autoAttack && frame.movement.x > .99f, "stick survives attack cancellation");
        require(input.touchUp(0, 0, 1, 0) && input.read().movement.isZero(), "release stick");
        require(input.touchDown(2066, 827, 0, 0) && input.touchUp(0, 0, 0, 0), "quick tap");
        require(input.read().autoAttack && !input.read().autoAttack, "quick tap lasts one frame");
        require(tap(layout.slots[0]), "sword slot");
        game.update(input.read(), 0);
        require(game.activeSlot == 0, "back to sword");
    }

    private void checkInteraction() {
        GameSession game = new GameSession();
        sync(game);
        require(!tap(layout.use), "no interaction during combat");
        for (Enemy enemy : game.enemies) game.damageEnemy(enemy, enemy.hp);
        sync(game);
        require(game.interaction() == GameSession.Interaction.OPEN && tap(layout.use), "open prompt");
        game.update(input.read(), 0);
        sync(game);
        require(game.room.isChestOpen() && game.interaction() == GameSession.Interaction.SWAP, "chest loot");
        require(tap(layout.use), "swap prompt");
        game.update(input.read(), 0);
        require(game.weaponSlots[0] == game.map.reward, "equip loot");
        game.x += 120;
        sync(game);
        require(!tap(layout.use) && !input.read().interact, "prompt gone out of range");
    }

    private void checkPauseAndRestart() {
        GameSession game = new GameSession();
        require(input.touchDown(350, 806, 3, 0) && input.touchDown(2066, 827, 1, 0), "hold both");
        require(tap(layout.pause), "pause");
        FrameCommands frame = input.read();
        require(frame.pause && !frame.autoAttack && frame.movement.isZero(), "pause clears pointers");
        game.update(frame, 0);
        sync(game);
        require(game.paused && !input.touchDown(2066, 827, 1, 0), "paused input blocked");
        require(tap(layout.pause), "resume");
        game.update(input.read(), 0);
        sync(game);
        require(!game.paused && !input.read().autoAttack, "resumed without attack");
        for (int i = 0; i < 3; i++) {
            game.paused = i == 0;
            game.heroHp = i == 1 ? 0 : 1;
            game.roomCompleted = i == 2;
            sync(game);
            require(tap(layout.restart), "restart");
            game.update(input.read(), 0);
            sync(game);
            require(!game.paused && !game.roomCompleted && game.heroHp == GameSession.HERO_MAX_HP, "new run");
        }
    }

    private void checkResize() {
        resize(1080, 2340, 0, 0, 120, 144);
        require(layout.pause.y + layout.pause.height <= (2340 - 120) * 480f / 1080, "top inset");
        require(layout.stick.y - layout.stick.radius >= 64, "bottom inset");
        require(tap(layout.slots[1]) && input.read().selectedSlot == 1, "portrait slot");
        resize(1920, 1080, 144, 126, 0, 0);
        require(layout.health.x == 72 && layout.stick.x - layout.stick.radius == 72, "left inset");
        require(layout.pause.x + layout.pause.width <= (1920 - 126) * 480f / 1080, "right inset");
        require(tap(layout.pause) && input.read().pause, "landscape pause");
    }

    private void sync(GameSession game) {
        input.setState(game.paused, game.heroHp == 0 || game.roomCompleted, game.interaction() != null);
    }

    private boolean tap(Rectangle button) {
        float scale = layout.viewport.getUnitsPerPixel();
        int x = Math.round((button.x + button.width / 2) / scale);
        int y = Gdx.graphics.getHeight() - Math.round((button.y + button.height / 2) / scale);
        boolean handled = input.touchDown(x, y, 4, 0);
        input.touchUp(x, y, 4, 0);
        return handled;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

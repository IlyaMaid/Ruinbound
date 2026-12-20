package com.aniki.ruinbound;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.*;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.io.File;
import java.io.FileOutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static com.aniki.ruinbound.MenuInput.Action.*;
import static android.view.MotionEvent.*;

/** Opt-in run on Android 7+. PixelCopy only reads the game's SurfaceView. */
public final class UiDeviceCheck extends Instrumentation {
    private SurfaceView surface;
    private Ruinbound app;
    private GameSession game;
    private TouchLayout layout;
    private float scale, initialX;
    private long down;
    private final StringBuilder log = new StringBuilder();

    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            String id = getTargetContext().getPackageName();
            check(id.endsWith(".ui95check"), "Needs the isolated test package");
            Activity activity = startActivitySync(new Intent()
                .setClassName(id, "com.aniki.ruinbound.android.AndroidLauncher")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            runOnMainSync(() -> surface = find(activity.getWindow().getDecorView()));
            check(surface != null, "GL surface");
            SystemClock.sleep(1200);
            gl(() -> {
                app = (Ruinbound) Gdx.app.getApplicationListener();
                check(app.getScreen() instanceof MainMenuScreen, "launch");
            });
            exercise();
            result.putString("stream", log + "UI checks passed\n");
            finish(Activity.RESULT_OK, result);
        } catch (Throwable t) {
            result.putString("stream", log + Log.getStackTraceString(t));
            finish(Activity.RESULT_CANCELED, result);
        }
    }

    private void exercise() throws Exception {
        capture("main");
        menu(CONTROLS);
        gl(() -> check(app.getScreen() instanceof ControlsScreen, "controls"));
        capture("controls");
        menu(BACK);
        menu(ABOUT);
        gl(() -> check(app.getScreen() instanceof AboutScreen, "about"));
        capture("about");
        menu(BACK);
        menu(NEW_GAME);
        gl(this::measure);
        capture("game");

        float sx = (layout.stick.x + layout.stick.radius / 2) * scale;
        float sy = surface.getHeight() - layout.stick.y * scale;
        float ax = layout.attack.x * scale;
        float ay = surface.getHeight() - layout.attack.y * scale;
        event(ACTION_DOWN, sx, sy);
        event(ACTION_POINTER_DOWN | (1 << ACTION_POINTER_INDEX_SHIFT), sx, sy, ax, ay);
        SystemClock.sleep(140);
        gl(() -> {
            TouchInputProcessor input = (TouchInputProcessor) Gdx.input.getInputProcessor();
            check(input.movement().x > .9f && input.attackHeld() && game.x > initialX, "move + attack");
        });
        capture("two-pointers");
        event(ACTION_POINTER_UP | (1 << ACTION_POINTER_INDEX_SHIFT), sx, sy, ax, ay);
        event(ACTION_UP, sx, sy);
        tap(layout.slots[1]);
        gl(() -> check(game.activeSlot == 1, "bow"));
        capture("bow");
        tap(layout.pause);
        gl(() -> check(game.paused, "pause"));
        capture("pause");
        menu(RESUME);
        gl(() -> check(!game.paused && game.activeSlot == 1, "resume"));
        tap(layout.pause);
        menu(RESTART);
        gl(() -> {
            check(!game.paused && game.activeSlot == 0, "restart");
            clearRoom();
            Rectangle r = game.room.chestBounds();
            game.x = r.x + r.width + 2;
            game.y = r.y + r.height / 2 - GameSession.SQUARE_SIZE / 2;
            check(game.showOpenChestPrompt(), "open prompt");
        });
        SystemClock.sleep(900);
        capture("chest");
        tap(layout.use);
        gl(() -> check(!game.room.canOpenChest() && game.interaction() == GameSession.Interaction.SWAP, "open chest"));
        capture("swap");
        tap(layout.use);
        gl(() -> {
            check(game.weaponSlots[0] == game.map.reward, "loot");
            game.x = game.map.exitX - GameSession.SQUARE_SIZE / 2;
            game.y = game.geometry.gate.y - GameSession.SQUARE_SIZE;
        });
        SystemClock.sleep(150);
        capture("gate");
        tap(layout.use);
        gl(() -> {
            check(game.roomNumber == 2, "exit button");
            game.hurtHero(game.heroHp);
        });
        SystemClock.sleep(300);
        gl(() -> check(Gdx.input.getInputProcessor() == null, "fall"));
        capture("fall");
        SystemClock.sleep(900);
        capture("defeat");
        menu(RETRY);
        gl(() -> check(game.heroHp == GameSession.HERO_MAX_HP, "retry"));
        for (int i = 1; i <= GameSession.ROOM_COUNT; i++) {
            final int room = i;
            gl(() -> {
                check(game.roomNumber == room, "enter " + room);
                game.heroHp = GameSession.HERO_MAX_HP;
                if (room == 12) game.y = 230;
            });
            SystemClock.sleep(1150);
            gl(() -> {
                Enemy e = game.enemies[0];
                log.append("room " + room + " fps=" + Gdx.graphics.getFramesPerSecond()
                    + " attack=" + e.attackState + " hp=" + game.heroHp + "\n");
            });
            capture(room == 12 ? "boss" : "room-" + room);
            if (room % 4 == 0) {
                SystemClock.sleep(650);
                gl(() -> check(game.heroHp < GameSession.HERO_MAX_HP, "boss hit " + room));
            }
            if (room == GameSession.ROOM_COUNT) break;
            gl(() -> {
                clearRoom();
                game.x = game.map.exitX - GameSession.SQUARE_SIZE / 2;
                game.y = game.geometry.gate.y - GameSession.SQUARE_SIZE;
                FrameCommands exit = new FrameCommands();
                exit.interact = true;
                game.update(exit, 0);
            });
        }
        gl(this::clearRoom);
        SystemClock.sleep(1400);
        gl(() -> check(game.roomCompleted, "victory"));
        capture("victory");
        menu(MAIN_MENU);
        gl(() -> check(app.getScreen() instanceof MainMenuScreen, "return"));
    }

    private void clearRoom() {
        for (Enemy e : game.enemies) game.damageEnemy(e, e.hp);
    }

    private static Rectangle bounds(com.badlogic.gdx.math.Circle c) {
        return new Rectangle(c.x - c.radius, c.y - c.radius, 2 * c.radius, 2 * c.radius);
    }

    private void measure() {
        game = ((GameScreen) app.getScreen()).session;
        initialX = game.x;
        int w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
        check(w == surface.getWidth() && h == surface.getHeight(), "size");
        FitViewport world = new FitViewport(GameSession.WORLD_WIDTH, GameSession.WORLD_HEIGHT);
        world.update(w, h, true);
        layout = new TouchLayout();
        layout.resize(w, h, world);
        scale = 1 / layout.viewport.getUnitsPerPixel();
        int l = Gdx.graphics.getSafeInsetLeft(), r = Gdx.graphics.getSafeInsetRight();
        int b = Gdx.graphics.getSafeInsetBottom(), t = Gdx.graphics.getSafeInsetTop();
        log.append(w + "x" + h + " density " + Gdx.graphics.getDensity()
            + " insets LRTB " + l + "/" + r + "/" + t + "/" + b + "\n");
        for (Rectangle box : new Rectangle[]{layout.health, layout.pause, layout.slots[0], layout.slots[1],
            layout.use, bounds(layout.stick), bounds(layout.attack)}) {
            check(box.x * scale >= l && box.y * scale >= b && (box.x + box.width) * scale <= w - r
                && (box.y + box.height) * scale <= h - t, "safe area " + box);
            log.append(Math.round(box.width * scale) + "x" + Math.round(box.height * scale) + " ");
        }
        log.append("\n");
    }

    private void menu(MenuInput.Action action) throws Exception {
        float[] point = new float[2];
        gl(() -> {
            MenuInput m = app.menu;
            check(Gdx.input.getInputProcessor() == m, "menu " + action);
            for (int i = 0; i < m.actions.length; i++) {
                if (m.actions[i] != action) continue;
                Rectangle r = m.buttons[i];
                point[0] = m.centerX;
                point[1] = m.centerY - (r.y + r.height / 2) * m.scale;
                return;
            }
            throw new AssertionError(action);
        });
        tap(point[0], point[1]);
    }

    private void tap(Rectangle r) {
        tap((r.x + r.width / 2) * scale, surface.getHeight() - (r.y + r.height / 2) * scale);
    }

    private void tap(float x, float y) {
        event(ACTION_DOWN, x, y);
        SystemClock.sleep(75);
        event(ACTION_UP, x, y);
        SystemClock.sleep(340);
    }

    private void event(int action, float... xy) {
        int count = xy.length / 2;
        PointerProperties[] props = new PointerProperties[count];
        PointerCoords[] coords = new PointerCoords[count];
        for (int i = 0; i < count; i++) {
            props[i] = new PointerProperties();
            props[i].id = i;
            props[i].toolType = TOOL_TYPE_FINGER;
            coords[i] = new PointerCoords();
            coords[i].x = xy[i * 2];
            coords[i].y = xy[i * 2 + 1];
            coords[i].pressure = coords[i].size = 1;
        }
        long now = SystemClock.uptimeMillis();
        if (action == ACTION_DOWN) down = now;
        MotionEvent e = MotionEvent.obtain(down, now, action, count, props, coords, 0, 0, 1, 1, 0, 0,
            InputDevice.SOURCE_TOUCHSCREEN, 0);
        runOnMainSync(() -> surface.dispatchTouchEvent(e));
        e.recycle();
    }

    private void capture(String name) throws Exception {
        Bitmap image = Bitmap.createBitmap(surface.getWidth(), surface.getHeight(), Bitmap.Config.ARGB_8888);
        CountDownLatch ready = new CountDownLatch(1);
        int[] status = {-1};
        PixelCopy.request(surface, image, code -> {
            status[0] = code;
            ready.countDown();
        }, new Handler(Looper.getMainLooper()));
        check(ready.await(4, TimeUnit.SECONDS) && status[0] == PixelCopy.SUCCESS, name);
        File folder = new File(getTargetContext().getExternalFilesDir(null), "screens");
        check(folder.isDirectory() || folder.mkdirs(), "output folder");
        try (FileOutputStream stream = new FileOutputStream(new File(folder, name + ".png"))) {
            check(image.compress(Bitmap.CompressFormat.PNG, 100, stream), "encode");
        } finally {
            image.recycle();
        }
        log.append(name + "\n");
    }

    private static SurfaceView find(View v) {
        if (v instanceof SurfaceView) return (SurfaceView) v;
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) {
                SurfaceView result = find(group.getChildAt(i));
                if (result != null) return result;
            }
        }
        return null;
    }

    private static void gl(Runnable action) throws Exception {
        CountDownLatch ready = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
        Gdx.app.postRunnable(() -> {
            try { action.run(); }
            catch (Throwable t) { error.set(t); }
            finally { ready.countDown(); }
        });
        check(ready.await(8, TimeUnit.SECONDS), "render thread timeout");
        if (error.get() != null) throw new AssertionError(error.get());
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}

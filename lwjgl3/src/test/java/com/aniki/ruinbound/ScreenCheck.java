package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Input;
import org.lwjgl.glfw.GLFWKeyCallback;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.math.Rectangle;

import static com.aniki.ruinbound.MenuInput.Action.*;
import static org.lwjgl.glfw.GLFW.*;

/** Drive the real screen lifecycle and renderer without opening a visible game window. */
public final class ScreenCheck extends Ruinbound {
    private boolean completed;

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setInitialVisible(false);
        config.disableAudio(true);
        config.setWindowedMode(640, 480);
        new Lwjgl3Application(new ScreenCheck(), config);
    }

    @Override public void create() {
        RoomScreenCheck.run();
        super.create();
    }

    @Override public void render() {
        // A second frame here means the Exit button did not shut down the application.
        require(!completed, "exit did not stop rendering");
        require(getScreen() instanceof MainMenuScreen, "initial menu");
        new VoxelTextureCheck(this).checkMenu();
        snapshot("main");
        click(CONTROLS);
        require(getScreen() instanceof ControlsScreen, "controls");
        snapshot("controls");
        key(Input.Keys.ESCAPE);
        require(getScreen() instanceof MainMenuScreen, "back from controls");
        key(Input.Keys.DOWN);
        key(Input.Keys.DOWN);
        key(Input.Keys.ENTER);
        require(getScreen() instanceof AboutScreen, "about");
        snapshot("about");
        click(BACK);
        require(getScreen() instanceof MainMenuScreen, "back from about");

        click(NEW_GAME);
        require(getScreen() instanceof GameScreen, "start");
        GameScreen play = (GameScreen) getScreen();
        GameSession run = play.session;
        snapshot("game");
        keyboard(play);
        play.restart();
        run.weaponSlots[0] = Weapon.CLEAVER;
        run.weaponSlots[1] = Weapon.REINFORCED_BOW;
        run.activeSlot = 1;
        snapshot("weapons");
        play.restart();
        for (Enemy e : run.enemies) run.damageEnemy(e, e.hp);
        Rectangle chest = run.room.chestBounds();
        run.x = chest.x + chest.width + 2;
        run.y = chest.y + chest.height / 2 - GameSession.SQUARE_SIZE / 2;
        require(run.showOpenChestPrompt(), "chest prompt");
        play.render(0);
        play.render(1f);
        capture("chest");
        FrameCommands interact = new FrameCommands();
        interact.interact = true;
        run.update(interact, 0);
        require(run.interaction() == GameSession.Interaction.SWAP, "swap prompt");
        snapshot("swap");
        play.restart();
        require(Gdx.input.getInputProcessor() == null, "desktop gameplay uses keyboard polling");
        run.hurtHero(1);
        pauseRun(run);
        snapshot("pause");
        key(Input.Keys.ESCAPE);
        require(!run.paused && run.heroHp == 2, "resume preserves run");
        pauseRun(run);
        click(RESTART);
        require(!run.paused && run.heroHp == GameSession.HERO_MAX_HP, "restart from pause");
        pauseRun(run);
        click(MAIN_MENU);
        require(getScreen() instanceof MainMenuScreen, "back from pause");
        click(NEW_GAME);
        require(getScreen() == play && play.session == run && !run.paused, "reuse game and session");

        for (boolean victory : new boolean[]{true, false}) {
            finishRun(run, victory);
            snapshot(victory ? "victory" : "defeat");
            click(RETRY);
            require(run.heroHp == GameSession.HERO_MAX_HP && !run.roomCompleted, "retry");
            finishRun(run, victory);
            click(MAIN_MENU);
            require(getScreen() instanceof MainMenuScreen, "menu after result");
            click(NEW_GAME);
            require(play.session == run && !run.roomCompleted && run.heroHp > 0, "new run after result");
        }
        pauseRun(run);
        click(MAIN_MENU);
        click(EXIT);
        completed = true;
        System.out.println("Screen checks passed");
    }

    private void pauseRun(GameSession run) {
        FrameCommands pause = new FrameCommands();
        pause.pause = true;
        run.update(pause, 0);
        super.render();
        require(run.paused && Gdx.input.getInputProcessor() == menu, "pause takes input");
    }

    private void finishRun(GameSession run, boolean victory) {
        GameScreen play = (GameScreen) getScreen();
        if (victory) {
            VoxelTextureCheck textures = new VoxelTextureCheck(this);
            textures.checkEquipment(play);
            FrameCommands exit = new FrameCommands();
            exit.interact = true;
            for (int room = 1; room <= GameSession.ROOM_COUNT; room++) {
                require(run.roomNumber == room, "enter room " + room);
                play.render(0);
                textures.check(run);
                captureRoom(play, run);
                textures.check(run);
                // Force the last hits through the real projectile loop, including gate and volley cleanup.
                for (Enemy enemy : run.enemies) {
                    run.projectiles.add(new Projectile(ShotOwner.HERO, ProjectileArt.ARROW,
                        enemy.cx(), enemy.cy(), 1, 0, enemy.hp));
                }
                play.render(0);
                require(run.room.isGateOpen() && run.projectiles.isEmpty(), "immediate clearance in " + room);
                if (room == GameSession.ROOM_COUNT) break;
                play.render(.36f);
                if (room == 4 || room == 8) capture("voxel-death-" + room);
                play.render(1.2f);
                run.x = run.map.exitX - GameSession.SQUARE_SIZE / 2;
                run.y = run.geometry.gate.y - GameSession.SQUARE_SIZE;
                run.update(exit, 0);
            }
            require(run.roomCompleted, "final boss defeated");
            require(Gdx.input.getInputProcessor() == null, "victory waits for boss death");
            play.render(.36f);
            capture("voxel-death-12");
            play.render(.6f);
            textures.finish();
        } else {
            run.hurtHero(run.heroHp);
        }
        super.render();
        if (!victory) {
            require(Gdx.input.getInputProcessor() == null, "no invisible retry during the fall");
            play.render(.4f);
            capture("fall");
            play.render(.5f);
        }
        require(menu.actions[0] == RETRY && Gdx.input.getInputProcessor() == menu, "result takes input");
    }

    private void captureRoom(GameScreen play, GameSession run) {
        switch (run.roomNumber) {
            case 1:
                capture("voxel-forest");
                run.x = 214;
                run.y = 172;
                play.render(0);
                play.render(EnemyType.RUNE_ARCHER.preparation);
                break;
            case 4:
            case 8:
                play.render(.45f);
                capture(run.roomNumber == 4 ? "voxel-golem" : "voxel-giant");
                return;
            case 5:
                play.render(.22f);
                capture("voxel-crypt");
                return;
            case 9:
                run.y = 211;
                play.render(0);
                capture("voxel-castle");
                play.render(EnemyType.MAGE.preparation);
                break;
            case 12:
                run.y = 253;
                play.render(.65f);
                capture("voxel-crown");
                run.y = 154;
                play.render(.60f);
                break;
            default: return;
        }
        require(run.projectiles.size() == (run.roomNumber == 12 ? 5 : 1), "volley in " + run.roomNumber);
        play.render(.09f);
        play.render(.09f);
        capture("voxel-shot-" + run.roomNumber);
    }

    // Feed the window's actual callback without sending OS keystrokes to a foreground app.
    private void keyboard(GameScreen play) {
        GameSession run = play.session;
        float x = run.x, y = run.y;
        press(play, GLFW_KEY_W);
        require(run.y > y, "W");
        press(play, GLFW_KEY_S);
        require(run.y == y, "S");
        press(play, GLFW_KEY_A);
        require(run.x < x, "A");
        press(play, GLFW_KEY_D);
        require(run.x == x, "D");
        press(play, GLFW_KEY_E);
        require(run.heroAttack != null && run.heroAttack.weapon == Weapon.SWORD, "E");
        for (int[] arrow : new int[][]{{GLFW_KEY_LEFT, -1, 0}, {GLFW_KEY_RIGHT, 1, 0},
            {GLFW_KEY_UP, 0, 1}, {GLFW_KEY_DOWN, 0, -1}}) {
            press(play, GLFW_KEY_Q);
            require(run.activeSlot == 1, "Q");
            press(play, arrow[0]);
            require(run.heroAttack != null && run.heroAttack.direction.epsilonEquals(arrow[1], arrow[2], .001f),
                "aim " + arrow[0]);
            play.render(.13f);
            require(run.projectiles.size() == 1, "arrow released");
            press(play, GLFW_KEY_R);
            require(run.activeSlot == 0 && run.heroAttack == null && run.projectiles.isEmpty(), "R");
        }
        for (Enemy e : run.enemies) run.damageEnemy(e, e.hp);
        Rectangle chest = run.room.chestBounds();
        run.x = chest.x + chest.width + 2;
        run.y = chest.y + chest.height / 2 - GameSession.SQUARE_SIZE / 2;
        press(play, GLFW_KEY_F);
        require(!run.room.canOpenChest() && run.interaction() == GameSession.Interaction.SWAP, "F open");
        press(play, GLFW_KEY_F);
        require(run.weaponSlots[0] == run.map.reward, "F swap");
        System.out.println("Desktop keyboard checks passed");
    }

    private void press(GameScreen play, int key) {
        long window = glfwGetCurrentContext();
        GLFWKeyCallback callback = glfwSetKeyCallback(window, null);
        glfwSetKeyCallback(window, callback);
        Lwjgl3Input input = (Lwjgl3Input) Gdx.input;
        callback.invoke(window, key, 0, GLFW_PRESS, 0);
        input.update();
        play.render(1f / 60);
        callback.invoke(window, key, 0, GLFW_RELEASE, 0);
        input.update();
        input.prepareNext();
    }

    private void key(int key) {
        require(Gdx.input.getInputProcessor().keyDown(key), "key " + key);
        Gdx.input.getInputProcessor().keyUp(key);
        super.render();
    }

    private void click(MenuInput.Action action) {
        require(Gdx.input.getInputProcessor() == menu, "menu input for " + action);
        for (int i = 0; i < menu.actions.length; i++) {
            if (menu.actions[i] != action) continue;
            int x = Math.round(menu.centerX);
            int y = Math.round(menu.centerY - (menu.buttons[i].y + menu.buttons[i].height / 2) * menu.scale);
            if (action == CONTROLS) {
                require(menu.mouseMoved(x, y) && menu.selected == i, "hover");
                snapshot("hover");
            }
            require(menu.touchDown(x, y, 0, Input.Buttons.LEFT), "press " + action);
            super.render();
            if (action == CONTROLS) capture("pressed");
            require(menu.touchUp(x, y, 0, Input.Buttons.LEFT), "release " + action);
            super.render();
            return;
        }
        throw new AssertionError("Missing button " + action);
    }

    private void snapshot(String name) {
        super.render();
        capture(name);
    }

    private void capture(String name) {
        Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(),
            Gdx.graphics.getBackBufferHeight());
        try {
            PixmapIO.writePNG(Gdx.files.absolute(System.getProperty("screenCheckDir")).child(name + ".png"),
                pixels, -1, true);
        } finally {
            pixels.dispose();
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

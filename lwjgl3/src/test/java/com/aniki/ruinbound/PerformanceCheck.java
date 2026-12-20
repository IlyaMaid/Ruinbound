package com.aniki.ruinbound;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.EnumSet;
import java.util.Locale;

/** Real GL frames, fixed simulation step. Synthetic load is confined to this test. */
public final class PerformanceCheck extends ApplicationAdapter {
    private static final int FRAMES = 300;
    private final GameSession game = new GameSession();
    private final FrameCommands commands = new FrameCommands();
    private final EnumSet<EnemyAttackState> attacks = EnumSet.noneOf(EnemyAttackState.class);
    private AssetLoader assets;
    private GameRenderer renderer;
    private int frame, cycle = 1, maxShots;
    private long start, previous, slowest, first, heap;

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setInitialVisible(false);
        config.disableAudio(true);
        config.setWindowedMode(640, 480);
        config.setForegroundFPS(60);
        config.useVsync(false);
        new Lwjgl3Application(new PerformanceCheck(), config);
    }

    @Override public void create() {
        System.out.println("GPU " + Gdx.gl.glGetString(GL20.GL_RENDERER));
        assets = new AssetLoader();
        renderer = new GameRenderer(assets);
        FitViewport view = new FitViewport(640, 480);
        view.update(640, 480, true);
        renderer.setProjection(view.getCamera().combined);
        previous = System.nanoTime();
    }

    @Override public void render() {
        if (frame == FRAMES) {
            report();
            if (game.roomNumber == 12 && cycle == Integer.getInteger("cycles", 5)) {
                Gdx.app.exit();
                return;
            }
            advance();
        }
        if (frame == 0) {
            start = previous;
            if (game.roomNumber == 9) crowd();
            if (game.roomNumber == 12) game.y = 230;
        }
        game.heroHp = GameSession.HERO_MAX_HP;
        game.update(commands, 1f / 60);
        if (game.roomNumber == 9) {
            while (game.projectiles.size() < 256) {
                int i = game.projectiles.size();
                game.projectiles.add(new Projectile(ShotOwner.ENEMY, ProjectileArt.MAGIC,
                    190 + i % 32 * 14, 120 + i / 32 * 32, 0, 1, 1));
            }
        }
        if (game.enemies[0].type.boss) attacks.add(game.enemies[0].attackState);
        maxShots = Math.max(maxShots, game.projectiles.size());
        renderer.draw(game, false, 1f / 60);
        long now = System.nanoTime();
        if (frame == 0) first = now - previous;
        else slowest = Math.max(slowest, now - previous);
        previous = now;
        Runtime runtime = Runtime.getRuntime();
        heap = Math.max(heap, runtime.totalMemory() - runtime.freeMemory());
        frame++;
    }

    private void crowd() {
        game.enemies = new Enemy[64];
        for (int i = 0; i < game.enemies.length; i++) {
            Enemy e = new Enemy(game.map.spawns[i % 3]);
            e.x = 174 + i % 8 * 64;
            e.y = 80 + i / 8 * 46;
            e.hp = e.type.health;
            e.attackState = EnemyAttackState.READY;
            game.enemies[i] = e;
        }
    }

    private void advance() {
        int room = game.roomNumber;
        if (room == 12) {
            commands.restart = true;
            cycle++;
        } else {
            for (Enemy e : game.enemies) game.damageEnemy(e, e.hp);
            game.x = game.map.exitX - GameSession.SQUARE_SIZE / 2;
            game.y = game.geometry.gate.y - GameSession.SQUARE_SIZE;
            commands.interact = true;
        }
        game.update(commands, 0);
        commands.restart = commands.interact = false;
        if (game.roomNumber != room % 12 + 1) throw new AssertionError("Exit " + room);
        frame = maxShots = 0;
        slowest = heap = 0;
        attacks.clear();
    }

    private void report() {
        System.out.printf(Locale.ROOT,
            "cycle=%d room=%d enemies=%d shots=%d fps=%.2f firstMs=%.2f maxOtherMs=%.2f heapMiB=%.2f %s%n",
            cycle, game.roomNumber, game.enemies.length, maxShots, FRAMES * 1e9 / (previous - start),
            first / 1e6, slowest / 1e6, heap / 1048576.0, attacks);
    }

    @Override public void dispose() {
        renderer.dispose();
        assets.dispose();
    }
}

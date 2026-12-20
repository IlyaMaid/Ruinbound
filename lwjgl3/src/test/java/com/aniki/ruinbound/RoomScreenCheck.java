package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

/** Capture complete rooms, including the areas beyond the scrolling 640 x 480 viewport. */
final class RoomScreenCheck {
    static void run() {
        AssetLoader assets = new AssetLoader();
        RenderContext context = new RenderContext();
        try {
            WorldRenderer world = new WorldRenderer(context, assets, new WeaponRenderer(context.batch, assets));
            GameSession game = new GameSession();
            FrameCommands exit = new FrameCommands();
            exit.interact = true;
            for (int i = 1; i <= GameSession.ROOM_COUNT; i++) {
                if (game.map.id != i) throw new AssertionError("Expected room " + i);
                capture(world, game, "room", 0);
                if (i == 10) checkDepth(world, game);
                for (Enemy enemy : game.enemies) game.damageEnemy(enemy, enemy.hp);
                capture(world, game, "fall", 0);
                game.x = game.map.width / 2f - 76;
                game.y = game.map.height / 2f - 20;
                capture(world, game, "cleared", 2);
                changed("room", "cleared", i, game.geometry.gate, 64);
                if (game.map.reward != null) {
                    if (!game.room.canOpenChest()) throw new AssertionError("Missing chest in room " + i);
                    game.update(exit, 0);
                    if (!game.room.isChestOpen()) throw new AssertionError("Chest did not open in room " + i);
                    capture(world, game, "reward", 0);
                    changed("cleared", "reward", i, game.room.chestBounds(), 68);
                }
                if (game.roomCompleted) break;
                game.x = game.map.exitX - GameSession.SQUARE_SIZE / 2;
                game.y = game.geometry.gate.y - GameSession.SQUARE_SIZE;
                game.update(exit, 0);
            }
        } finally {
            context.dispose();
            assets.dispose();
        }
    }

    private static void checkDepth(WorldRenderer world, GameSession game) {
        RoomObstacle a = game.map.cover[0], b = game.map.cover[1];
        Enemy knight = game.enemies[1];
        game.x = a.x + (a.width - GameSession.SQUARE_SIZE) / 2;
        knight.x = b.x + (b.width - knight.size) / 2;
        game.y = a.y + a.height;
        knight.y = b.y + b.height;
        capture(world, game, "behind", 0);
        game.y = a.y - GameSession.SQUARE_SIZE;
        knight.y = b.y - knight.size;
        capture(world, game, "front", 0);
        for (RoomObstacle base : new RoomObstacle[]{a, b}) {
            // Both actors must remain visible through the top without erasing the base.
            changed("room", "behind", 10, new Rectangle(base.x, base.y + base.height, base.width, 48), 48);
            changed("room", "front", 10, new Rectangle(base.x, base.y - 36, base.width, 36), 36);
        }
    }

    private static FileHandle file(String name, int room) {
        return Gdx.files.absolute(System.getProperty("screenCheckDir")).child(name + "-" + room + ".png");
    }

    private static void changed(String a, String b, int room, Rectangle bounds, int height) {
        Pixmap before = new Pixmap(file(a, room)), after = new Pixmap(file(b, room));
        try {
            int count = 0;
            for (int x = (int)bounds.x; x < bounds.x + bounds.width; x++) {
                for (int dy = 0; dy < height; dy++) {
                    int y = before.getHeight() - 1 - (int)bounds.y - dy;
                    if (before.getPixel(x, y) != after.getPixel(x, y)) count++;
                }
            }
            if (count < 40) throw new AssertionError("No visible change: " + a + " to " + b + " in " + room);
        } finally {
            before.dispose();
            after.dispose();
        }
    }

    private static void capture(WorldRenderer world, GameSession game, String name, float delta) {
        int w = game.map.width, h = game.map.height;
        float dx = MathUtils.clamp(game.x + 20 - 320, 0, w - 640);
        float dy = MathUtils.clamp(game.y + 20 - 240, 0, h - 480);
        Matrix4 projection = new Matrix4().setToOrtho2D(0, 0, w, h).translate(Math.round(dx), Math.round(dy), 0);
        FrameBuffer target = new FrameBuffer(Pixmap.Format.RGBA8888, w, h, false);
        target.begin();
        try {
            ScreenUtils.clear(.11f, .14f, .115f, 1);
            world.draw(game, projection, false, game.roomCompleted, delta);
            Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, w, h);
            try {
                PixmapIO.writePNG(file(name, game.map.id), pixels, -1, true);
            } finally {
                pixels.dispose();
            }
        } finally {
            target.end();
            target.dispose();
        }
    }
}

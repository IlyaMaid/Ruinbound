package com.aniki.ruinbound;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import org.junit.jupiter.api.Test;

import static com.aniki.ruinbound.EnemyAttackState.*;
import static org.junit.jupiter.api.Assertions.*;

class EnemyAnimationTest {
    private static final JsonValue ROSTER = new JsonReader().parse(new FileHandle("../assets/voxel93/roster.json"));
    private static final JsonValue CHARACTERS = ROSTER.get("characters");
    private static final int[][] AXES = {{0, -1}, {-1, 0}, {1, 0}, {0, 1}};

    @Test
    void allFramesUseAuthoredDirectionDurationAndLayerOrder() {
        int clips = 0, frames = 0;
        assertEquals(10, CHARACTERS.size);
        for (JsonValue character : CHARACTERS) {
            EnemyAnimation.Model model = new EnemyAnimation.Model(character);
            assertEquals(character.name, model.id);
            assertEquals(character.getInt("scale"), model.scale);
            for (JsonValue data : character.get("clips")) {
                clips++;
                AnimationClip clip = model.clips.get(data.name);
                for (int d = 0; d < AXES.length; d++) {
                    int elapsed = 0;
                    for (int i = 0; i < data.get("ms").size; i++) {
                        JsonValue f = clip.frames[d][i];
                        frames++;
                        assertEquals(ROSTER.get("directions").getString(d), f.getString("dir"));
                        assertEquals(i, f.getInt("frame"));
                        assertEquals(i, clip.index(elapsed));
                        elapsed += f.getInt("ms");
                        assertEquals(i, clip.index(elapsed - 1));
                        assertArrayEquals(new int[]{80 * i, 80 * d, 80, 80}, f.get("rect").asIntArray());
                        assertEquals(2, f.get("feet").size);
                        for (JsonValue layer : f.get("order")) assertTrue(data.has(layer.asString()));
                    }
                    assertEquals(clip.duration, elapsed);
                }
            }
        }
        assertEquals(54, clips);
        assertEquals(1408, frames);
    }

    @Test
    void everyAttackCrossesTheEventBoundaryOnlyWhenAiResolvesIt() {
        int events = 0;
        for (JsonValue character : CHARACTERS) {
            EnemyType type = EnemyType.valueOf(character.getString("role"));
            for (JsonValue clip : character.get("clips")) {
                JsonValue event = clip.get("event");
                if (event.isNull()) continue;
                events++;
                GameSession game = new GameSession();
                boolean dash = clip.name.equals("dash");
                boolean marks = clip.name.equals("marks");
                int distance = dash || type == EnemyType.MAGE ? 180 : 45;
                int half = type.boss ? 32 : 16;
                Enemy enemy = TestEnemies.at(type, 320 - distance - half, 240 - half);
                game.enemies = new Enemy[]{enemy};
                enemy.alternate = marks;
                EnemyAnimation animation = new EnemyAnimation(new EnemyAnimation.Model(character), enemy);
                FrameCommands none = new FrameCommands();
                game.update(none, 0);
                assertTrue(enemy.warning(), character.name);
                animation.update(enemy, 0, false);
                assertEquals(clip.name, animation.action);
                assertEquals(0, animation.frame().getInt("frame"));
                game.update(none, type.preparation * .99f);
                animation.update(enemy, 2, false);
                assertEquals(event.getInt("frame") - 1, animation.frame().getInt("frame"));
                assertEquals(GameSession.HERO_MAX_HP, game.heroHp);
                assertTrue(game.projectiles.isEmpty());
                game.damageEnemy(enemy, 1);
                game.update(none, type.preparation * .02f);
                animation.update(enemy, .02f, false);
                assertEquals(event.getInt("frame"), animation.frame().getInt("frame"));
                assertEquals(clip.name, animation.action);
                if (dash) {
                    assertEquals(DASH, enemy.attackState);
                    game.update(none, .14f);
                    animation.update(enemy, .14f, false);
                    assertTrue(animation.frame().getInt("frame") > event.getInt("frame"));
                } else {
                    assertEquals(RECOVERY, enemy.attackState);
                    assertNotNull(enemy.resolvedAttack);
                    if (type.ranged && !marks) assertEquals(type.boss ? 5 : 1, game.projectiles.size());
                    else assertEquals(GameSession.HERO_MAX_HP - (type.boss && !marks ? 2 : 1), game.heroHp);
                    game.update(none, type.recovery * .99f);
                    animation.update(enemy, type.recovery * .99f, false);
                    assertEquals(clip.get("phases").get("active").getInt(1), animation.frame().getInt("frame"));
                }
            }
        }
        assertEquals(14, events);
    }

    @Test
    void hitReactionCannotHideTheLastWindupPoseOrRelease() {
        GameSession game = new GameSession();
        Enemy archer = TestEnemies.at(EnemyType.RUNE_ARCHER, 204, 224);
        game.enemies = new Enemy[]{archer};
        EnemyAnimation.Model model = new EnemyAnimation.Model(CHARACTERS.get("grove_watcher"));
        EnemyAnimation animation = new EnemyAnimation(model, archer);
        FrameCommands none = new FrameCommands();
        game.update(none, 0);
        game.damageEnemy(archer, 1);
        game.update(none, .05f);
        animation.update(archer, .05f, false);
        assertEquals("damage", animation.action);
        game.update(none, .42f);
        animation.update(archer, .42f, false);
        int release = model.clips.get("attack").eventFrame;
        assertEquals("attack", animation.action);
        assertEquals(release - 1, animation.frame().getInt("frame"));
        game.update(none, .04f);
        animation.update(archer, .04f, false);
        assertEquals(release, animation.frame().getInt("frame"));
        assertEquals(1, game.projectiles.size());
    }

    @Test
    void cancellationDoesNotReleaseAShot() {
        GameSession game = new GameSession();
        Enemy enemy = TestEnemies.at(EnemyType.RUNE_ARCHER, 204, 224);
        game.enemies = new Enemy[]{enemy};
        EnemyAnimation animation = new EnemyAnimation(new EnemyAnimation.Model(CHARACTERS.get("grove_watcher")), enemy);
        game.update(new FrameCommands(), 0);
        animation.update(enemy, 0, false);
        assertEquals("attack", animation.action);
        game.x += 80;
        game.update(new FrameCommands(), enemy.type.preparation);
        animation.update(enemy, 1, false);
        assertEquals("idle", animation.action);
        assertTrue(game.projectiles.isEmpty());
    }

    @Test
    void loopsDamageAndDetachedDeathPauseAndExpireForEverySpawn() {
        for (JsonValue character : CHARACTERS) {
            EnemyAnimation.Model model = new EnemyAnimation.Model(character);
            Enemy enemy = TestEnemies.at(EnemyType.valueOf(character.getString("role")), 120, 80);
            EnemyAnimation animation = new EnemyAnimation(model, enemy);
            for (int d = 0; d < AXES.length; d++) {
                enemy.facing.set(AXES[d][0], AXES[d][1]);
                enemy.walkTime = 0;
                animation.update(enemy, 0, false);
                assertSame(model.clips.get("idle").frames[d][0], animation.frame());
                animation.update(enemy, .35f, false);
                assertSame(model.clips.get("idle").frames[d][model.clips.get("idle").index(350)], animation.frame());
                enemy.walkTime = (model.clips.get("walk").duration + 130) / 1000f;
                animation.update(enemy, .01f, false);
                assertSame(model.clips.get("walk").frames[d][1], animation.frame());
            }
            enemy.walkTime = 0;
            enemy.hp--;
            animation.update(enemy, .1f, false);
            assertSame(model.clips.get("damage").frames[3][0], animation.frame());
            animation.update(enemy, 2, true);
            assertSame(model.clips.get("damage").frames[3][0], animation.frame());
            animation.update(enemy, 1, false);
            assertEquals("idle", animation.action);
            enemy.hp = 0;
            animation.update(enemy, .1f, false);
            assertTrue(animation.dying());
            assertSame(model.clips.get("death").frames[3][0], animation.frame());
            float cx = enemy.cx();
            enemy.x += 100;
            enemy.y += 100;
            assertTrue(animation.update(null, 5, true));
            assertTrue(animation.update(null, (model.clips.get("death").duration - 5) / 1000f, false));
            assertEquals(cx, animation.cx);
            assertEquals(80, animation.feetY);
            assertEquals(model.clips.get("death").frames[3].length - 1, animation.frame().getInt("frame"));
            assertFalse(animation.update(null, .01f, false));
        }
    }
}

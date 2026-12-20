package com.aniki.ruinbound;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

final class GameSession {
    static final float WORLD_WIDTH = 640f;
    static final float WORLD_HEIGHT = 480f;
    static final int ROOM_COUNT = Campaign.ROOMS.length;
    private static final float ROOM_MARGIN = 48f;
    private static final float WALL_THICKNESS = 16f;
    private static final float GATE_WIDTH = 72f;
    static final int HERO_MAX_HP = 3;
    private static final float ARROW_TIP_OFFSET = 12f;
    private static final float WALK_FRAME_TIME = 0.10f;
    private static final float INTERACTION_RADIUS = 60f;
    static final float SQUARE_SIZE = 40f;
    private static final float MOVE_SPEED = 240f;
    private static final float ATTACK_REACH = 52f;
    private static final float ATTACK_HALF_WIDTH = 24f;
    static final float ATTACK_DURATION = 0.12f;
    static final float ENEMY_SIZE = 32f;
    static final int CROWN_FAN_HALF_COUNT = 2;
    static final float CROWN_FAN_STEP_DEGREES = 15f;
    private static final float PROJECTILE_SPEED = 360f;
    static final float PROJECTILE_HALF_SIZE = 3f;

    enum Weapon {
        // Damage, windup, recovery, reach/aim range, melee half-width, art and HUD name.
        SWORD(1,.10f,.18f,52,24,"sword","Меч"),
        BOW(1,.12f,.16f,300,0,"bow","Лук"),
        HEAVY_SWORD(2,.10f,.18f,52,24,"heavy-sword","Тяжёлый меч"),
        REINFORCED_BOW(2,.12f,.16f,300,0,"reinforced-bow","Усиленный лук"),
        FOREST_SPEAR(2,.12f,.21f,98,18,"spear","Лесное копьё"),
        HUNTER_BOW(2,.065f,.13f,340,0,"hunter","Охотничий лук"),
        CLEAVER(3,.19f,.32f,58,50,"cleaver","Могильный тесак"),
        CROSSBOW(5,.24f,.68f,390,0,"crossbow","Арбалет"),
        SABRE(4,.10f,.22f,78,32,"sabre","Клинок рыцаря"),
        STAFF(2,.18f,.31f,355,0,"staff","Рунный посох");

        final boolean ranged;
        final int damage, labelRow;
        final float windup, recovery, reach, halfWidth;
        final String spriteName, title;

        Weapon(int damage, float windup, float recovery, float reach, float halfWidth, String art, String title) {
            ranged = halfWidth == 0;
            this.damage = damage;
            this.windup = windup;
            this.recovery = recovery;
            this.reach = reach;
            this.halfWidth = halfWidth;
            labelRow = ordinal();
            spriteName = art;
            this.title = title;
        }
    }

    static class HeroAttack {
        final Weapon weapon;
        final Vector2 direction;

        HeroAttack(Weapon weapon, float directionX, float directionY) {
            this.weapon = weapon;
            direction = new Vector2(directionX, directionY);
        }

        float windup() {
            return weapon.windup;
        }

        float recovery() {
            return weapon.recovery;
        }
    }

    static class FloorWeapon {
        final float x;
        final float y;
        Weapon weapon;

        FloorWeapon(float x, float y, Weapon weapon) {
            this.x = x;
            this.y = y;
            this.weapon = weapon;
        }
    }

    enum ShotOwner {
        HERO, ENEMY
    }

    enum ProjectileArt {
        ARROW, MAGIC
    }

    enum EnemyAttackState {
        READY, MELEE_WINDUP, RANGED_WINDUP, FLOOR_WARNING, DASH_WARNING, DASH, RECOVERY
    }

    enum EnemyType {
        STONE_GUARD("Каменный страж",3,110,160,68,.5f,1,false,false),
        RUNE_ARCHER("Рунный стрелок",3,110,160,135,.5f,1,true,false),
        GOLEM("Древний голем",18,90,800,102,.83f,1.35f,false,true),
        ZOMBIE("Зомби",4,75,275,60,.62f,.95f,false,false),
        RUNNER("Быстрый зомби",3,148,280,54,.36f,.81f,false,false),
        GIANT("Сшитый гигант",26,104,880,126,.95f,1.52f,false,true),
        KNIGHT("Рыцарь",6,115,300,76,.58f,.91f,false,false),
        MAGE("Маг",4,90,360,232,.64f,1.1f,true,false),
        CROWN("Коронованный маг",32,88,920,325,1.25f,1.55f,true,true);

        final String title;
        final int health;
        final float speed, detection, attackRange, preparation, recovery;
        final boolean ranged, boss;

        EnemyType(String title, int hp, float speed, float detection, float reach, float preparation,
                  float recovery, boolean ranged, boolean boss) {
            this.title = title;
            health = hp;
            this.speed = speed;
            this.detection = detection;
            attackRange = reach;
            this.preparation = preparation;
            this.recovery = recovery;
            this.ranged = ranged;
            this.boss = boss;
        }
    }

    static class Enemy {
        static final float BLAST_RADIUS = 54;
        final Vector2[] marks = {new Vector2(), new Vector2(), new Vector2()};
        final float size;
        boolean alternate;
        float dashLength, dashStartLength, retreatTime;
        float walkTime;
        EnemyAttackState resolvedAttack;

        float cx() { return x + size / 2; }
        float cy() { return y + size / 2; }

        boolean warning() {
            return attackState != EnemyAttackState.READY && attackState != EnemyAttackState.RECOVERY;
        }
        final EnemyType type;
        final Weapon drop;
        final float spawnX;
        final float spawnY;
        final Vector2 facing = new Vector2(0f, -1f);
        float x;
        float y;
        int hp;
        EnemyAttackState attackState;
        float attackTime;

        Enemy(Campaign.Spawn spawn) {
            this.drop = spawn.drop;
            EnemyType type = spawn.type;
            float spawnX = spawn.x, spawnY = spawn.y;
            this.type = type;
            size = type.boss ? 64 : ENEMY_SIZE;
            this.spawnX = spawnX;
            this.spawnY = spawnY;
        }
    }

    // All five spheres from one cast share this flag.
    private static class Volley {
        boolean hitHero;
    }

    static class Projectile {
        private Volley volley;
        final ShotOwner owner;
        final ProjectileArt art;
        final int damage;
        final float velocityX;
        final float velocityY;
        float x;
        float y;

        Projectile(ShotOwner owner, ProjectileArt art, float x, float y, float directionX, float directionY,
                   int damage) {
            this.owner = owner;
            this.art = art;
            this.damage = damage;
            this.x = x;
            this.y = y;
            velocityX = directionX * PROJECTILE_SPEED;
            velocityY = directionY * PROJECTILE_SPEED;
        }
    }

    Campaign.Map map;
    final Rectangle leftWall = new Rectangle();
    final Rectangle rightWall = new Rectangle();
    final Rectangle bottomWall = new Rectangle();
    final Rectangle gate = new Rectangle();
    final Rectangle upperLeftWall = new Rectangle();
    final Rectangle upperRightWall = new Rectangle();
    Room room;
    private final ArrayDeque<HeroAttack> queuedAttacks = new ArrayDeque<>();
    private final Vector2 heroGrip = new Vector2();
    private final float[] recoveryLeft = new float[Weapon.values().length];
    final Weapon[] weaponSlots = new Weapon[2];
    final List<FloorWeapon> floorWeapons = new ArrayList<>();
    private RoomCollision collision;
    private final Rectangle projectileTarget = new Rectangle();
    final List<Projectile> projectiles = new ArrayList<>();
    private final Vector2 movement = new Vector2();
    final Vector2 facing = new Vector2(0f, 1f);
    Enemy[] enemies;
    int roomNumber;
    private final Vector2 enemyToHero = new Vector2();
    final Polygon attackArea = new Polygon(new float[] {
        0f, -ATTACK_HALF_WIDTH, ATTACK_REACH, -ATTACK_HALF_WIDTH,
        ATTACK_REACH, ATTACK_HALF_WIDTH, 0f, ATTACK_HALF_WIDTH
    });
    private final Polygon enemyHitbox = new Polygon(new float[] {
        0f, 0f, ENEMY_SIZE, 0f, ENEMY_SIZE, ENEMY_SIZE, 0f, ENEMY_SIZE
    });
    float x;
    float y;
    int heroHp;
    int activeSlot;
    boolean paused;
    boolean roomCompleted;
    float attackTime;
    boolean heavySwordTrail;
    private float heroWalkTime;
    int heroWalkFrame;
    HeroAttack heroAttack;
    float heroAttackTime;
    boolean heroAttackReleased;

    GameSession() {
        resetRun();
    }

    private void resetRun() {
        paused = false;
        heroHp = HERO_MAX_HP;
        java.util.Arrays.fill(recoveryLeft, 0f);
        weaponSlots[0] = Weapon.SWORD;
        weaponSlots[1] = Weapon.BOW;
        activeSlot = 0;
        enterRoom(1);
    }

    private void enterRoom(int number) {
        roomNumber = number;
        map = Campaign.ROOMS[number - 1];
        float m = ROOM_MARGIN, t = WALL_THICKNESS;
        Rectangle floor = new Rectangle(m, m, map.width - 2*m, map.height - 2*m);
        leftWall.set(m, m, t, floor.height);
        rightWall.set(map.width - m - t, m, t, floor.height);
        bottomWall.set(m+t, m, floor.width - 2*t, t);
        gate.set(map.exitX - GATE_WIDTH/2, map.height - m - t, GATE_WIDTH, t);
        upperLeftWall.set(m+t, gate.y, gate.x - m - t, t);
        float end = gate.x + gate.width;
        upperRightWall.set(end, gate.y, rightWall.x - end, t);
        room = new Room(floor, gate, map.reward != null);
        collision = new RoomCollision(leftWall, rightWall, bottomWall, upperLeftWall, upperRightWall,
            gate, map.cover, map.height);
        x = map.startX;
        y = map.startY;
        enemies = new Enemy[map.spawns.length];
        for (int i = 0; i < enemies.length; i++) {
            Campaign.Spawn spawn = map.spawns[i];
            Enemy enemy = enemies[i] = new Enemy(spawn);
            enemy.x = collision.clampToRoomX(enemy.spawnX, enemy.size);
            enemy.y = collision.clampToRoomY(enemy.spawnY, enemy.size);
            enemy.hp = enemy.type.health;
            enemy.facing.set(0f, -1f);
            enemy.attackState = EnemyAttackState.READY;
            enemy.attackTime = 0f;
        }
        roomCompleted = false;
        floorWeapons.clear();
        projectiles.clear();
        facing.set(0f, 1f);
        attackTime = 0f;
        heavySwordTrail = false;
        heroWalkTime = 0f;
        heroWalkFrame = -1;
        cancelHeroAttacks();
    }

    void update(FrameCommands commands, float deltaTime) {
        if (commands.restart) {
            resetRun();
            return;
        }
        if (heroHp == 0 || roomCompleted) return;

        if (commands.pause) {
            paused = !paused;
            return;
        }
        if (paused) return;
        for (int i = 0; i < recoveryLeft.length; i++) {
            recoveryLeft[i] = Math.max(0f, recoveryLeft[i] - deltaTime);
        }
        movement.set(commands.movement).nor().scl(MOVE_SPEED * deltaTime);

        float nextX = collision.moveX(room, x, y, movement.x, SQUARE_SIZE);
        float nextY = collision.moveY(room, nextX, y, movement.y, SQUARE_SIZE);
        if (nextX != x || nextY != y) {
            facing.set(nextX - x, nextY - y).nor();
            heroWalkTime += deltaTime;
            heroWalkFrame = (int) (heroWalkTime / WALK_FRAME_TIME) % HeroPose.DIRECTION_COUNT;
        } else {
            heroWalkTime = 0f;
            heroWalkFrame = -1;
        }
        float previousY = y;
        x = nextX;
        y = nextY;
        if (crossedExit(previousY) || (commands.interact && nearExit())) {
            if (roomNumber == ROOM_COUNT) roomCompleted = true;
            else enterRoom(roomNumber + 1);
            return;
        }

        boolean fighting = !room.isGateOpen();
        updateProjectiles(deltaTime);
        if (!roomCompleted && heroHp > 0) updateHeroActions(commands, deltaTime);
        // A hit can open the gate inside the projectile iterator or during a melee attack.
        if (fighting && room.isGateOpen()) {
            projectiles.removeIf(shot -> shot.owner == ShotOwner.ENEMY);
        }
        if (roomCompleted) return;
        for (Enemy enemy : enemies) {
            if (heroHp == 0) break;
            if (enemy.hp <= 0) continue;
            float oldX = enemy.x;
            float oldY = enemy.y;
            updateEnemy(enemy, deltaTime);
            boolean walking = enemy.attackState == EnemyAttackState.READY
                && (enemy.x != oldX || enemy.y != oldY);
            enemy.walkTime = walking ? enemy.walkTime + deltaTime : 0f;
        }
    }

    boolean nearExit() {
        return room.isGateOpen() && Math.abs(x + SQUARE_SIZE/2 - map.exitX) <= gate.width/2
            && y + SQUARE_SIZE >= gate.y - 28;
    }

    enum Interaction {
        EXIT, OPEN, SWAP
    }

    Interaction interaction() {
        if (nearExit()) return Interaction.EXIT;
        if (showOpenChestPrompt()) return Interaction.OPEN;
        return nearestFloorWeapon() != null ? Interaction.SWAP : null;
    }

    private boolean crossedExit(float previousY) {
        float thresholdY = gate.y + gate.height;
        return room.isGateOpen() && previousY < thresholdY && y >= thresholdY
            && x >= gate.x && x + SQUARE_SIZE <= gate.x + gate.width;
    }

    private void updateHeroActions(FrameCommands commands, float deltaTime) {
        attackTime = Math.max(0f, attackTime - deltaTime);
        int slot = commands.switchSlot ? 1 - activeSlot : commands.selectedSlot;
        if (slot >= 0 && slot < weaponSlots.length && slot != activeSlot) {
            activeSlot = slot;
            cancelHeroAttacks();
        }
        if (commands.interact) interactWithLoot();

        Weapon weapon = weaponSlots[activeSlot];
        if (commands.autoAttack && heroAttack == null && queuedAttacks.isEmpty()) {
            Vector2 aim = autoAim(weapon);
            queuedAttacks.addLast(new HeroAttack(weapon, aim.x, aim.y));
        } else if (weapon.ranged) {
            if (queuedAttacks.isEmpty() && !commands.shotDirection.isZero()) {
                queuedAttacks.addLast(new HeroAttack(weapon, commands.shotDirection.x, commands.shotDirection.y));
            }
        } else if (queuedAttacks.isEmpty() && commands.swingSword) {
            queuedAttacks.addLast(new HeroAttack(weapon, facing.x, facing.y));
        }
        advanceHeroAttack(deltaTime);
    }

    private final Vector2 aimDirection = new Vector2();

    private Vector2 autoAim(Weapon weapon) {
        float cx = x + SQUARE_SIZE/2, cy = y + SQUARE_SIZE/2;
        float best = weapon.ranged ? weapon.reach : Float.POSITIVE_INFINITY;
        aimDirection.set(facing);
        for (Enemy e : enemies) {
            if (e.hp == 0) continue;
            float dx = e.cx() - cx, dy = e.cy() - cy;
            float distance = Vector2.len(dx, dy);
            if (distance == 0 || distance > best || blocked(cx, cy, dx, dy)) continue;
            if (!weapon.ranged) {
                float extent = (Math.abs(dx) + Math.abs(dy)) / distance;
                if (distance > weapon.reach + (SQUARE_SIZE+e.size)*extent/2) continue;
            }
            best = distance;
            aimDirection.set(dx, dy).nor();
        }
        return aimDirection;
    }

    private void advanceHeroAttack(float deltaTime) {
        if (heroAttack != null) {
            heroAttackTime += deltaTime;
            if (!heroAttackReleased && heroAttackTime >= heroAttack.windup()) {
                heroAttackReleased = true;
                recoveryLeft[heroAttack.weapon.ordinal()] = heroAttack.recovery();
                heroAttackTime = 0f;
                if (heroAttack.weapon.ranged) releaseHeroArrow(heroAttack);
                else swingSword(heroAttack.weapon, heroAttack.direction);
                return;
            }
            if (!heroAttackReleased) return;
        }
        if (recoveryLeft[weaponSlots[activeSlot].ordinal()] > 0f) {
            return;
        }
        heroAttack = queuedAttacks.pollFirst();
        heroAttackReleased = false;
        heroAttackTime = 0f;
    }

    private void cancelHeroAttacks() {
        queuedAttacks.clear();
        heroAttack = null;
        heroAttackReleased = false;
        heroAttackTime = 0f;
    }

    private void releaseHeroArrow(HeroAttack attack) {
        int direction = HeroPose.directionIndex(attack.direction);
        HeroPose.locateGrip(heroGrip, x + SQUARE_SIZE / 2f, y,
            HeroPose.FRAME_WIDTH, HeroPose.FRAME_HEIGHT, direction, heroWalkFrame);
        float centerX = x + SQUARE_SIZE / 2f;
        float centerY = y + SQUARE_SIZE / 2f;
        float tipX = heroGrip.x + attack.direction.x * ARROW_TIP_OFFSET;
        float tipY = heroGrip.y + attack.direction.y * ARROW_TIP_OFFSET;
        ProjectileArt art = attack.weapon == Weapon.STAFF ? ProjectileArt.MAGIC : ProjectileArt.ARROW;
        int spread = attack.weapon == Weapon.STAFF ? 1 : 0;
        for (int i=-spread; i<=spread && !roomCompleted; i++) {
            Vector2 ray = new Vector2(attack.direction).rotateDeg(i*13);
            Projectile shot = new Projectile(ShotOwner.HERO, art, centerX, centerY, ray.x, ray.y,
                attack.weapon.damage);
            // All rays start at the grip and sweep the path to the release point.
            if (advanceProjectile(shot, tipX - centerX, tipY - centerY)) projectiles.add(shot);
        }
    }

    private void interactWithLoot() {
        FloorWeapon loot = nearestFloorWeapon();
        if (chestTakesInteraction(loot) && room.openChest()) {
            Rectangle chest = room.chestBounds();
            float dropX = chest.x + chest.width + 14f;
            float dropY = chest.y + chest.height / 2f;
            for (FloorWeapon item : floorWeapons) {
                if (Vector2.dst2(item.x, item.y, dropX, dropY) < 28f * 28f) {
                    dropX = chest.x - 14f;
                    break;
                }
            }
            floorWeapons.add(new FloorWeapon(dropX, dropY, map.reward));
        } else if (loot != null) {
            Weapon previous = weaponSlots[activeSlot];
            weaponSlots[activeSlot] = loot.weapon;
            loot.weapon = previous;
            cancelHeroAttacks();
        }
    }

    private FloorWeapon nearestFloorWeapon() {
        FloorWeapon nearest = null;
        float bestDistance = INTERACTION_RADIUS * INTERACTION_RADIUS;
        for (FloorWeapon loot : floorWeapons) {
            float distance = distanceToHeroSquared(loot.x, loot.y);
            if (distance <= bestDistance && (nearest == null || distance < bestDistance)) {
                bestDistance = distance;
                nearest = loot;
            }
        }
        return nearest;
    }

    boolean showOpenChestPrompt() {
        return chestTakesInteraction(nearestFloorWeapon());
    }

    private boolean chestTakesInteraction(FloorWeapon nearestWeapon) {
        if (!room.canOpenChest()) return false;
        Rectangle chest = room.chestBounds();
        float chestDistance = distanceToHeroSquared(chest.x + chest.width / 2f, chest.y + chest.height / 2f);
        return chestDistance <= INTERACTION_RADIUS * INTERACTION_RADIUS
            && (nearestWeapon == null || chestDistance <= distanceToHeroSquared(nearestWeapon.x, nearestWeapon.y));
    }

    private float distanceToHeroSquared(float targetX, float targetY) {
        return Vector2.dst2(x + SQUARE_SIZE / 2f, y + SQUARE_SIZE / 2f, targetX, targetY);
    }

    private void damageEnemy(Enemy enemy, int damage) {
        if (enemy.hp == 0) return;
        enemy.hp = Math.max(0, enemy.hp - damage);
        if (enemy.hp > 0) return;

        if (enemy.drop != null) {
            float dropX = enemy.cx();
            float dropY = enemy.cy();
            // Keep the drop away from the reward point on the right.
            Rectangle chest = room.chestBounds();
            if (chest.contains(dropX, dropY)) dropX = chest.x - 14f;
            floorWeapons.add(new FloorWeapon(dropX, dropY, enemy.drop));
        }
        if (allEnemiesDefeated()) {
            room.markCleared();
            if (roomNumber == ROOM_COUNT) roomCompleted = true;
        }
    }

    private boolean allEnemiesDefeated() {
        for (Enemy enemy : enemies) {
            if (enemy.hp > 0) return false;
        }
        return true;
    }

    private void swingSword(Weapon sword, Vector2 direction) {
        float heroHalfSize = SQUARE_SIZE / 2f;
        float heroCenterX = x + heroHalfSize;
        float heroCenterY = y + heroHalfSize;
        float frontOffset = heroHalfSize * (Math.abs(direction.x) + Math.abs(direction.y));
        attackArea.setScale(sword.reach/ATTACK_REACH, sword.halfWidth/ATTACK_HALF_WIDTH);
        attackArea.setPosition(heroCenterX + direction.x * frontOffset, heroCenterY + direction.y * frontOffset);
        attackArea.setRotation(direction.angleDeg());
        attackTime = ATTACK_DURATION;
        heavySwordTrail = sword == Weapon.HEAVY_SWORD;

        Enemy nearest = null;
        float nearestDistance = Float.POSITIVE_INFINITY;
        for (Enemy enemy : enemies) {
            if (enemy.hp == 0) continue;
            float toEnemyX = enemy.cx() - heroCenterX;
            float toEnemyY = enemy.cy() - heroCenterY;
            float distance = toEnemyX * toEnemyX + toEnemyY * toEnemyY;
            if (distance >= nearestDistance || blocked(heroCenterX, heroCenterY, toEnemyX, toEnemyY)) continue;

            enemyHitbox.setScale(enemy.size/ENEMY_SIZE, enemy.size/ENEMY_SIZE);
            enemyHitbox.setPosition(enemy.x, enemy.y);
            if (Intersector.overlapConvexPolygons(attackArea, enemyHitbox)) {
                if (sword == Weapon.CLEAVER) {
                    damageEnemy(enemy, sword.damage);
                    continue;
                }
                nearest = enemy;
                nearestDistance = distance;
            }
        }
        if (nearest != null) damageEnemy(nearest, sword.damage);
    }

    private void updateEnemy(Enemy e, float dt) {
        EnemyType type = e.type;
        enemyToHero.set(x + SQUARE_SIZE/2 - e.cx(), y + SQUARE_SIZE/2 - e.cy());
        float distance = enemyToHero.len();
        boolean visible = !blocked(e.cx(), e.cy(), enemyToHero.x, enemyToHero.y);
        if (e.attackState != EnemyAttackState.READY) {
            advanceEnemyAttack(e, dt, distance, visible);
            return;
        }
        if (!visible || distance > type.detection) return;
        if (distance > 0) e.facing.set(enemyToHero).nor();
        if (type == EnemyType.MAGE && distance < 140 && !e.alternate) {
            moveEnemy(e, -type.speed * dt);
            // Give ground for a limited time, even when backed into a corner.
            e.retreatTime += dt;
            if (e.retreatTime < .45f) return;
            e.retreatTime = 0;
        }
        boolean rush = type == EnemyType.RUNNER && distance > type.attackRange && distance <= 200;
        if (rush || (type.boss && !type.ranged && (e.alternate || distance > type.attackRange) && distance < 360 && distance > 0)) {
            e.attackState = EnemyAttackState.DASH_WARNING;
            e.attackTime = type.preparation;
            e.dashLength = Math.min(rush ? 155 : type == EnemyType.GIANT ? 345 : 290, distance + 36);
            e.dashStartLength = e.dashLength;
            e.alternate = false;
        } else if (distance <= type.attackRange) {
            e.attackState = type.ranged ? EnemyAttackState.RANGED_WINDUP : EnemyAttackState.MELEE_WINDUP;
            e.attackTime = type.preparation;
            if (type == EnemyType.CROWN && e.alternate) {
                e.attackState = EnemyAttackState.FLOOR_WARNING;
                for (int i=0; i<e.marks.length; i++) {
                    e.marks[i].set(x + SQUARE_SIZE/2 + (i-1)*110, y + SQUARE_SIZE/2);
                }
            }
            e.alternate = !e.alternate;
        } else {
            moveEnemy(e, Math.min(type.speed * dt, distance - type.attackRange));
        }
    }

    private void moveEnemy(Enemy e, float step) {
        e.x = collision.moveX(room, e.x, e.y, e.facing.x * step, e.size);
        e.y = collision.moveY(room, e.x, e.y, e.facing.y * step, e.size);
    }

    private void advanceEnemyAttack(Enemy e, float dt, float distance, boolean visible) {
        if (e.attackState == EnemyAttackState.DASH) {
            float step = Math.min(e.dashLength, dt * 500);
            float oldX = e.cx(), oldY = e.cy();
            float wall = collision.firstObstacleHit(room, oldX, oldY, e.facing.x*step, e.facing.y*step, e.size/2-.01f);
            moveEnemy(e, step * Math.min(1, wall));
            e.dashLength -= step;
            projectileTarget.set(x, y, SQUARE_SIZE, SQUARE_SIZE);
            if (RoomCollision.segmentHitFraction(projectileTarget, oldX, oldY,
                    e.cx()-oldX, e.cy()-oldY, e.size/2) <= 1 && visible) {
                hurtHero(1);
                recover(e, null);
            } else if (wall <= 1 || e.dashLength <= 0) recover(e, null);
            return;
        }
        if (e.attackState == EnemyAttackState.RANGED_WINDUP && e.type != EnemyType.CROWN
            && visible && distance > 0) {
            e.facing.set(enemyToHero).nor();
        }
        if (e.attackState == EnemyAttackState.RANGED_WINDUP && !visible) {
            recover(e, null);
            return;
        }
        e.attackTime -= dt;
        if (e.attackTime > 0) return;
        switch (e.attackState) {
            case RECOVERY:
                e.resolvedAttack = null;
                e.attackState = EnemyAttackState.READY;
                return;
            case DASH_WARNING:
                e.attackState = EnemyAttackState.DASH;
                return;
            case MELEE_WINDUP:
                if (distance <= e.type.attackRange && visible) hurtHero(e.type.boss ? 2 : 1);
                break;
            case FLOOR_WARNING:
                for (Vector2 mark : e.marks) {
                    if (distanceToHeroSquared(mark.x,mark.y) <= Enemy.BLAST_RADIUS*Enemy.BLAST_RADIUS) {
                        hurtHero(1);
                        break;
                    }
                }
                break;
            case RANGED_WINDUP:
                if (distance > e.type.attackRange) {
                    recover(e, null);
                    return;
                }
                fireEnemy(e);
                break;
            default: break;
        }
        recover(e, e.attackState);
    }

    private void fireEnemy(Enemy e) {
        boolean crown = e.type == EnemyType.CROWN;
        Vector2 direction = crown || enemyToHero.isZero() ? e.facing : enemyToHero.nor();
        Volley volley = crown ? new Volley() : null;
        int spread = crown ? CROWN_FAN_HALF_COUNT : 0;
        ProjectileArt art = e.type == EnemyType.RUNE_ARCHER ? ProjectileArt.ARROW : ProjectileArt.MAGIC;
        for (int i=-spread; i<=spread; i++) {
            Vector2 ray = new Vector2(direction).rotateDeg(i * CROWN_FAN_STEP_DEGREES);
            Projectile shot = new Projectile(ShotOwner.ENEMY, art, e.cx(), e.cy(), ray.x, ray.y, 1);
            shot.volley = volley;
            projectiles.add(shot);
        }
    }

    private void recover(Enemy e, EnemyAttackState resolvedAttack) {
        e.resolvedAttack = resolvedAttack;
        e.attackState = EnemyAttackState.RECOVERY;
        e.attackTime = e.type.recovery;
    }

    private void hurtHero(int damage) {
        heroHp = Math.max(0, heroHp - damage);
    }

    private void updateProjectiles(float deltaTime) {
        Iterator<Projectile> shots = projectiles.iterator();
        while (shots.hasNext() && heroHp > 0 && !roomCompleted) {
            Projectile shot = shots.next();
            if (shot.owner == ShotOwner.ENEMY && room.isGateOpen()) continue;
            if (!advanceProjectile(shot, shot.velocityX * deltaTime, shot.velocityY * deltaTime)) shots.remove();
        }
    }

    private boolean advanceProjectile(Projectile shot, float dx, float dy) {
        float obstacleHit = collision.firstObstacleHit(room, shot.x, shot.y, dx, dy, PROJECTILE_HALF_SIZE);

        float targetHit = Float.POSITIVE_INFINITY;
        Enemy enemyHit = null;
        if (shot.owner == ShotOwner.ENEMY) {
            projectileTarget.set(x, y, SQUARE_SIZE, SQUARE_SIZE);
            targetHit = RoomCollision.segmentHitFraction(projectileTarget, shot.x, shot.y, dx, dy, PROJECTILE_HALF_SIZE);
        } else {
            for (Enemy enemy : enemies) {
                if (enemy.hp == 0) continue;
                projectileTarget.set(enemy.x, enemy.y, enemy.size, enemy.size);
                float hit = RoomCollision.segmentHitFraction(projectileTarget, shot.x, shot.y, dx, dy, PROJECTILE_HALF_SIZE);
                if (hit < targetHit) {
                    targetHit = hit;
                    enemyHit = enemy;
                }
            }
        }

        if (targetHit < obstacleHit) {
            if (enemyHit != null) damageEnemy(enemyHit, shot.damage);
            else if (shot.volley == null || !shot.volley.hitHero) {
                hurtHero(shot.damage);
                if (shot.volley != null) shot.volley.hitHero = true;
            }
            return false;
        }
        if (obstacleHit <= 1f) return false;

        shot.x += dx;
        shot.y += dy;
        return shot.y - PROJECTILE_HALF_SIZE <= map.height;
    }

    private boolean blocked(float startX, float startY, float dx, float dy) {
        return collision.firstObstacleHit(room, startX, startY, dx, dy, 0f) <= 1f;
    }
}

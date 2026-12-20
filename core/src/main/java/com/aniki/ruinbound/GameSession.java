package com.aniki.ruinbound;

import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

final class GameSession {
    static final float WORLD_WIDTH = 640f;
    static final float WORLD_HEIGHT = 480f;
    static final int ROOM_COUNT = Campaign.ROOMS.length;
    private static final float ROOM_MARGIN = 48f;
    private static final float WALL_THICKNESS = 16f;
    private static final float GATE_WIDTH = 72f;
    static final int HERO_MAX_HP = 3;
    private static final float WALK_FRAME_TIME = 0.10f;
    private static final float INTERACTION_RADIUS = 60f;
    static final float SQUARE_SIZE = 40f;
    private static final float MOVE_SPEED = 240f;
    static final float ATTACK_DURATION = 0.12f;
    static final int CROWN_FAN_HALF_COUNT = 2;
    static final float CROWN_FAN_STEP_DEGREES = 15f;

    private final CombatSystem combat = new CombatSystem();
    private final EnemyAI enemyAI = new EnemyAI();
    private final ProjectileSystem projectileSystem = new ProjectileSystem();

    Campaign.Map map;
    final Rectangle leftWall = new Rectangle();
    final Rectangle rightWall = new Rectangle();
    final Rectangle bottomWall = new Rectangle();
    final Rectangle gate = new Rectangle();
    final Rectangle upperLeftWall = new Rectangle();
    final Rectangle upperRightWall = new Rectangle();
    Room room;
    RoomCollision collision;
    int roomNumber;
    boolean paused;
    boolean roomCompleted;

    Enemy[] enemies;
    final List<Projectile> projectiles = new ArrayList<>();
    final Weapon[] weaponSlots = new Weapon[2];
    final List<FloorWeapon> floorWeapons = new ArrayList<>();

    private final Vector2 movement = new Vector2();
    final Vector2 facing = new Vector2(0f, 1f);
    float x;
    float y;
    int heroHp;
    int activeSlot;
    private float heroWalkTime;
    int heroWalkFrame;

    final Polygon attackArea = CombatSystem.createAttackArea();
    float attackTime;
    boolean heavySwordTrail;
    HeroAttack heroAttack;
    float heroAttackTime;
    boolean heroAttackReleased;

    GameSession() {
        resetRun();
    }

    private void resetRun() {
        paused = false;
        heroHp = HERO_MAX_HP;
        combat.resetRecovery();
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
        combat.cancelHeroAttacks(this);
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
        combat.updateRecovery(deltaTime);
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
        projectileSystem.update(this, deltaTime);
        if (!roomCompleted && heroHp > 0) updateHeroActions(commands, deltaTime);
        // A hit can open the gate inside the projectile iterator or during a melee attack.
        if (fighting && room.isGateOpen()) {
            ProjectileSystem.removeEnemyShots(projectiles);
        }
        if (!roomCompleted) enemyAI.update(this, deltaTime);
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
        int slot = commands.switchSlot ? 1 - activeSlot : commands.selectedSlot;
        if (slot >= 0 && slot < weaponSlots.length && slot != activeSlot) {
            activeSlot = slot;
            combat.cancelHeroAttacks(this);
        }
        if (commands.interact) interactWithLoot();

        HeroAttack released = combat.updateHeroAttack(this, commands, deltaTime);
        if (released == null) return;
        if (released.weapon.ranged) projectileSystem.releaseHeroArrow(this, released);
        else combat.swingSword(this, released);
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
            combat.cancelHeroAttacks(this);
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

    float distanceToHeroSquared(float targetX, float targetY) {
        return Vector2.dst2(x + SQUARE_SIZE / 2f, y + SQUARE_SIZE / 2f, targetX, targetY);
    }

    void damageEnemy(Enemy enemy, int damage) {
        if (enemy.hp == 0) return;
        enemy.hp = Math.max(0, enemy.hp - damage);
        if (enemy.hp == 0) onEnemyDefeated(enemy);
    }

    void hurtHero(int damage) {
        heroHp = Math.max(0, heroHp - damage);
    }

    private void onEnemyDefeated(Enemy enemy) {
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

    boolean blocked(float startX, float startY, float dx, float dy) {
        return collision.firstObstacleHit(room, startX, startY, dx, dy, 0f) <= 1f;
    }
}

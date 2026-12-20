package com.aniki.ruinbound;

import com.badlogic.gdx.math.Vector2;

/** Isolated combat scenarios followed by a full playthrough using only FrameCommands. */
public final class CampaignCheck {
    private final GameSession game = new GameSession();
    private final FrameCommands input = new FrameCommands();

    public static void main(String[] args) {
        new CampaignCheck().checkVolley();
        new CampaignCheck().checkClear();
        new CampaignCheck().checkRecovery();
        new CampaignCheck().checkMelee(Weapon.SWORD);
        new CampaignCheck().checkMelee(Weapon.CLEAVER);
        new CampaignCheck().checkBowHit();
        new CampaignCheck().checkBlockedShots();
        new CampaignCheck().checkDash(EnemyType.RUNNER);
        new CampaignCheck().checkDash(EnemyType.GOLEM);
        new CampaignCheck().checkDash(EnemyType.GIANT);
        System.out.println("Combat checks passed");
        new CampaignCheck().play();
    }

    private void checkVolley() {
        placeEnemy(EnemyType.CROWN, 288, 263);
        int maxShots = 0;
        for (int i = 0; i < 95; i++) {
            tick(0, 0, false, false);
            maxShots = Math.max(maxShots, game.projectiles.size());
        }
        require(maxShots == 5, "expected five projectiles in one fan");
        require(game.heroHp == GameSession.HERO_MAX_HP - 1, "one fan must deal one damage");
    }

    private void checkClear() {
        game.damageEnemy(game.enemies[0], game.enemies[0].hp);
        Enemy last = game.enemies[1];
        last.hp = 1;
        game.projectiles.add(new Projectile(ShotOwner.HERO,
            ProjectileArt.ARROW, last.cx(), last.cy(), 1, 0, 1));
        game.projectiles.add(new Projectile(ShotOwner.ENEMY,
            ProjectileArt.ARROW, game.x - 6, game.y + 20, 1, 0, 1));
        tick(0, 0, false, false);
        require(game.room.isGateOpen() && game.projectiles.isEmpty(), "shots after clear");
        require(game.heroHp == GameSession.HERO_MAX_HP, "damage after clear");

        // With the gate already open, there is no gate transition to trigger bulk removal.
        Projectile arrow = new Projectile(ShotOwner.HERO, ProjectileArt.ARROW, game.x, game.y, 1, 0, 1);
        game.projectiles.add(new Projectile(ShotOwner.ENEMY,
            ProjectileArt.ARROW, game.x - 6, game.y + 20, 1, 0, 1));
        game.projectiles.add(arrow);
        tick(0, 0, false, false);
        require(game.projectiles.size() == 1 && game.projectiles.get(0) == arrow && arrow.x > game.x,
            "only the hero's arrow should advance after clear");
        require(game.heroHp == GameSession.HERO_MAX_HP, "damage with open gate");
    }

    private void checkRecovery() {
        game.weaponSlots[0] = Weapon.CROSSBOW;
        input.shotDirection.set(1, 0);
        tick(0, 0, false, false);
        input.shotDirection.setZero();
        for (int i = 0; i < 15; i++) tick(0, 0, false, false);
        require(game.heroAttackReleased, "first shot");
        input.selectedSlot = 1;
        tick(0, 0, false, false);
        input.selectedSlot = 0;
        input.shotDirection.set(1, 0);
        tick(0, 0, false, false);
        input.shotDirection.setZero();
        require(game.heroAttack == null, "switch bypassed crossbow recovery");
        for (int i = 0; i < 40; i++) tick(0, 0, false, false);
        require(game.heroAttack != null && !game.heroAttackReleased, "queued shot after recovery");
    }

    private Enemy createEnemy(EnemyType type, int x, int y) {
        Enemy enemy = new Enemy(new EnemySpawn(type, x, y));
        enemy.x = x;
        enemy.y = y;
        enemy.attackState = EnemyAttackState.READY;
        enemy.hp = type.health;
        return enemy;
    }

    private Enemy placeEnemy(EnemyType type, int x, int y) {
        Enemy enemy = createEnemy(type, x, y);
        game.enemies = new Enemy[] {enemy};
        return enemy;
    }

    private void checkMelee(Weapon weapon) {
        Enemy near = createEnemy(EnemyType.STONE_GUARD, 344, 224);
        Enemy far = createEnemy(EnemyType.STONE_GUARD, 368, 224);
        game.enemies = new Enemy[] {far, near};
        game.weaponSlots[0] = weapon;
        game.facing.set(1, 0);
        input.swingSword = true;
        tick(0, 0, false, false);
        input.swingSword = false;
        for (int i = 0; i < 12; i++) tick(0, 0, false, false);
        require(near.hp == near.type.health - weapon.damage, weapon + " nearest target");
        int farDamage = weapon == Weapon.CLEAVER ? weapon.damage : 0;
        require(far.hp == far.type.health - farDamage, weapon + " second target");
        require(game.room.isGateOpen() == (weapon == Weapon.CLEAVER), weapon + " gate after melee");
    }

    private void checkBowHit() {
        Enemy target = placeEnemy(EnemyType.STONE_GUARD, 480, 224);
        input.selectedSlot = 1;
        input.shotDirection.set(1, 0);
        tick(0, 0, false, false);
        input.shotDirection.setZero();
        for (int i = 0; i < 8; i++) tick(0, 0, false, false);
        require(game.projectiles.size() == 1, "bow release");
        for (int i = 0; i < 30; i++) tick(0, 0, false, false);
        require(target.hp == target.type.health - Weapon.BOW.damage, "arrow damage");
        require(game.projectiles.isEmpty(), "arrow remained after hit");
    }

    private void checkBlockedShots() {
        // In one frame the first two paths cross a crate, the third crosses the left wall.
        Enemy target = placeEnemy(EnemyType.STONE_GUARD, 500, 288);
        game.y = 284;
        game.projectiles.add(new Projectile(ShotOwner.HERO, ProjectileArt.ARROW, 360, 304, 1, 0, 1));
        game.projectiles.add(new Projectile(ShotOwner.ENEMY, ProjectileArt.ARROW, 500, 304, -1, 0, 1));
        game.projectiles.add(new Projectile(ShotOwner.HERO, ProjectileArt.ARROW, 100, 240, -1, 0, 1));
        game.update(input, .5f);
        require(game.projectiles.isEmpty(), "arrow crossed a wall or cover");
        require(target.hp == target.type.health && game.heroHp == GameSession.HERO_MAX_HP, "hit through cover");
    }

    private void checkDash(EnemyType type) {
        Enemy enemy = placeEnemy(type, 144, type.boss ? 208 : 224);
        tick(0, 0, false, false);
        require(enemy.attackState == EnemyAttackState.DASH_WARNING, type + " dash warning");
        for (int i = 0; i < 60 && enemy.attackState == EnemyAttackState.DASH_WARNING; i++) {
            tick(0, 0, false, false);
        }
        require(enemy.attackState == EnemyAttackState.DASH && enemy.x == enemy.spawnX, type + " dash start");
        for (int i = 0; i < 30 && enemy.attackState == EnemyAttackState.DASH; i++) {
            tick(0, 0, false, false);
        }
        require(enemy.attackState == EnemyAttackState.RECOVERY && enemy.x > enemy.spawnX, type + " dash end");
        require(game.heroHp == GameSession.HERO_MAX_HP - 1, type + " dash damage");
    }

    private void tick(float dx, float dy, boolean attack, boolean use) {
        input.movement.set(dx, dy);
        input.autoAttack = attack;
        input.interact = use;
        game.update(input, 1f / 60);
        input.selectedSlot = -1;
        require(game.heroHp > 0, "hero defeated");
    }

    private void require(boolean ok, String reason) {
        if (!ok) throw new AssertionError("Room " + game.roomNumber + " at " + game.x + "," + game.y + " " + reason);
    }

    private void walk(float x, float y) {
        for (int frame = 0; frame < 500; frame++) {
            float dx = x - game.x - GameSession.SQUARE_SIZE/2;
            float dy = y - game.y - GameSession.SQUARE_SIZE/2;
            if (Vector2.len(dx, dy) < 3) return;
            tick(dx, dy, false, false);
        }
        throw new AssertionError("Path blocked in room " + game.roomNumber);
    }

    private void fight(int n, int frame) {
        Enemy nearest = null;
        float best = Float.POSITIVE_INFINITY;
        float x = game.x + GameSession.SQUARE_SIZE/2;
        float y = game.y + GameSession.SQUARE_SIZE/2;
        for (Enemy e : game.enemies) {
            if (e.hp <= 0) continue;
            float distance = Vector2.dst(e.cx(), e.cy(), x, y);
            if (distance < best) {
                nearest = e;
                best = distance;
            }
        }
        require(nearest != null, "gate still locked");
        float dx = 0, dy = 0;
        if (best > game.weaponSlots[1].reach - 15) {
            dx = nearest.cx() - x;
            dy = nearest.cy() - y;
        }
        // Dodge charges sideways and step beyond the cover before shooting.
        if (nearest.type.boss && nearest.warning()
            && (nearest.attackTime < .55 || nearest.attackState == EnemyAttackState.DASH)) {
            dx = frame < 150 ? 1 : -1;
            dy = 0;
        }
        if ((n <= 2 && nearest.type == EnemyType.STONE_GUARD && y < 372)
            || (n >= 3 && !nearest.type.boss && y < game.map.height/2 + 20)) {
            dx = 0;
            dy = 1;
        }
        if ((n == 10 && frame > 94 && frame < 148) || (n == 7 && frame > 62 && frame < 105)) {
            dx = 0;
            dy = -1;
        }
        if (n == 11 && frame >= 72) {
            dx = 0;
            dy = y > 194 ? -1 : 0;
        }
        if (n == 12) {
            dx = 0;
            dy = y < 186 ? 1 : 0;
            if (frame >= 20 && frame < 88) {
                dx = frame < 54 ? 1 : -1;
                dy = 0;
            }
            if (frame >= 166 && frame < 190) dy = 1;
        }
        tick(dx, dy, true, false);
    }

    private boolean gateBlocksExit() {
        return game.collision.firstObstacleHit(game.room, game.map.exitX, game.geometry.gate.y - 1,
            0, game.geometry.gate.height + 2, 0) <= 1;
    }

    private void play() {
        input.selectedSlot = 1;
        for (int n = 1; n <= GameSession.ROOM_COUNT; n++) {
            require(game.map.id == n && game.roomNumber == n, "room order");
            require(game.x == game.map.startX && game.y == game.map.startY, "hero spawn");
            require(!game.room.isGateOpen() && !game.room.hasChest(), "bad initial state");
            require(gateBlocksExit(), "closed gate does not block exit");
            for (int f = 0; !game.room.isGateOpen() && f < 2400; f++) fight(n, f);
            require(game.room.isGateOpen(), "timed out");
            require(!gateBlocksExit(), "open gate still blocks exit");
            for (Enemy e : game.enemies) require(e.hp == 0, "premature clear");
            System.out.println(game.map.region + " " + n + " cleared, HP " + game.heroHp);
            if (n == GameSession.ROOM_COUNT) break;
            int cx = game.map.width/2, cy = game.map.height/2;
            walk(cx, cy);
            if (game.map.reward != null) {
                tick(0, 0, false, true);
                require(game.room.isChestOpen(), "chest");
                walk(cx + 32, cy);
                // Keep the hunter bow when picking up the crossbow.
                input.selectedSlot = game.map.reward.ranged && n != 6 ? 1 : 0;
                tick(0, 0, false, true);
                require(game.weaponSlots[game.activeSlot] == game.map.reward, "exchange");
                input.selectedSlot = 1;
                walk(cx, cy);
            }
            walk(game.map.exitX, game.geometry.gate.y - 20);
            int hp = game.heroHp;
            Weapon[] weapons = game.weaponSlots.clone();
            tick(0, 0, false, true);
            require(game.roomNumber == n+1 && game.heroHp == hp, "exit");
            require(java.util.Arrays.equals(weapons, game.weaponSlots), "weapons lost");
            require(game.projectiles.isEmpty() && game.floorWeapons.isEmpty(), "stale objects");
        }
        require(game.roomCompleted, "missing victory");
        input.restart = true;
        tick(0, 0, false, false);
        require(!game.roomCompleted && game.roomNumber == 1 && game.heroHp == GameSession.HERO_MAX_HP, "restart");
    }
}

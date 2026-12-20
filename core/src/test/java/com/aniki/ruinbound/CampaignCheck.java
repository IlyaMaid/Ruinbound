package com.aniki.ruinbound;

import com.badlogic.gdx.math.Vector2;
import com.aniki.ruinbound.GameSession.Enemy;
import com.aniki.ruinbound.GameSession.EnemyType;
import com.aniki.ruinbound.GameSession.EnemyAttackState;

/** Isolated combat scenarios followed by a full playthrough using only FrameCommands. */
public final class CampaignCheck {
    private final GameSession game = new GameSession();
    private final FrameCommands input = new FrameCommands();

    public static void main(String[] args) {
        new CampaignCheck().checkVolley();
        new CampaignCheck().checkClear();
        new CampaignCheck().checkRecovery();
        new CampaignCheck().play();
    }

    private void checkVolley() {
        Enemy boss = new Enemy(new Campaign.Spawn(EnemyType.CROWN, 288, 263));
        boss.x = boss.spawnX;
        boss.y = boss.spawnY;
        boss.attackState = EnemyAttackState.READY;
        boss.hp = boss.type.health;
        game.enemies = new Enemy[] {boss};
        for (int i = 0; i < 95; i++) tick(0, 0, false, false);
        require(game.heroHp == GameSession.HERO_MAX_HP - 1, "one fan must deal one damage");
    }

    private void checkClear() {
        game.enemies[0].hp = 0;
        Enemy last = game.enemies[1];
        last.hp = 1;
        game.projectiles.add(new GameSession.Projectile(GameSession.ShotOwner.HERO,
            GameSession.ProjectileArt.ARROW, last.cx(), last.cy(), 1, 0, 1));
        game.projectiles.add(new GameSession.Projectile(GameSession.ShotOwner.ENEMY,
            GameSession.ProjectileArt.ARROW, game.x - 6, game.y + 20, 1, 0, 1));
        tick(0, 0, false, false);
        require(game.room.isGateOpen() && game.projectiles.isEmpty(), "shots after clear");
        require(game.heroHp == GameSession.HERO_MAX_HP, "damage after clear");
    }

    private void checkRecovery() {
        game.weaponSlots[0] = GameSession.Weapon.CROSSBOW;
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
        System.out.println("Combat checks passed");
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

    private void play() {
        input.selectedSlot = 1;
        for (int n = 1; n <= GameSession.ROOM_COUNT; n++) {
            require(!game.room.isGateOpen() && !game.room.hasChest(), "bad initial state");
            for (int f = 0; !game.room.isGateOpen() && f < 2400; f++) fight(n, f);
            require(game.room.isGateOpen(), "timed out");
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
            walk(game.map.exitX, game.gate.y - 20);
            int hp = game.heroHp;
            GameSession.Weapon[] weapons = game.weaponSlots.clone();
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


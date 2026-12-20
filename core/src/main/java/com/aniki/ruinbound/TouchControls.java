package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

final class TouchControls extends InputAdapter implements Disposable {
    private enum Art {
        ATTACK_BASE, ATTACK_RING, PRESSED_RING, JOYSTICK_BASE, JOYSTICK_KNOB, SLOT_BASE, SLOT_ACTIVE,
        SLOT_INACTIVE, PAUSE, HEART, OPEN_CHEST, SWAP, EXIT, SWORD, BOW, STAFF
    }

    private final java.util.EnumMap<Art, Texture> textures = new java.util.EnumMap<>(Art.class);

    TouchControls() {
        for (Art art : Art.values()) {
            Texture texture = new Texture("ui/"+art.name()+".png");
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.put(art,texture);
        }
    }

    private final ScreenViewport viewport = new ScreenViewport();
    private final FrameCommands commands = new FrameCommands();
    private final Vector2 point = new Vector2();
    private final Vector2 movement = new Vector2();
    private final Circle stick = new Circle(), attack = new Circle();
    private final Rectangle[] slots = {new Rectangle(), new Rectangle()};
    private final Rectangle use = new Rectangle(), pause = new Rectangle(), restart = new Rectangle();
    private final Rectangle health = new Rectangle();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = HudFont.load();
    private int movePointer = -1, attackPointer = -1, selected = -1;
    private boolean pressed, interact, togglePause, retry, paused, finished;
    private GameSession.Interaction action;

    void resize(int width, int height, Viewport game) {
        float scale = 480f / Math.min(width, height);
        viewport.setUnitsPerPixel(scale);
        viewport.update(width, height, true);
        float w = viewport.getWorldWidth(), h = viewport.getWorldHeight();
        float margin = 24 * Gdx.graphics.getDensity();
        float left = Math.max(margin, Gdx.graphics.getSafeInsetLeft()) * scale + 8;
        float right = w - Math.max(margin, Gdx.graphics.getSafeInsetRight()) * scale - 8;
        float top = h - Gdx.graphics.getSafeInsetTop() * scale - 12;
        float bottom = Math.max(50, Math.max(margin, Gdx.graphics.getSafeInsetBottom()) * scale + 8);
        float field = game.getScreenX() * scale;
        float radius = MathUtils.clamp((field-left)/2, 48, 72);
        stick.set(left + Math.max(radius, (field-left)/2), bottom+radius, radius);
        float unit = MathUtils.clamp((right - w + field)/164f, .78f, 1f);
        float cx = right - Math.max(82*unit, (right-w+field)/2);
        attack.set(cx, bottom + 64*unit, 60*unit);
        for (int i=0; i<2; i++) slots[i].set(cx + (i*80-76)*unit, bottom+144*unit, 72*unit, 56*unit);
        use.set(cx-62*unit, bottom+212*unit, 124*unit, 52*unit);
        health.set(left, top-28, 144, 28);
        pause.set(right-60, top-48, 60, 48);
        restart.set(w/2-76, h/2-85, 152, 52);
        reset();
    }

    FrameCommands read() {
        commands.movement.set(movement);
        commands.autoAttack = pressed || attackPointer >= 0;
        commands.selectedSlot = selected;
        commands.interact = interact;
        commands.pause = togglePause;
        commands.restart = retry;
        clearActions();
        return commands;
    }

    private void clearActions() {
        selected = -1;
        pressed = interact = togglePause = retry = false;
    }

    void reset() {
        movePointer = attackPointer = -1;
        movement.setZero();
        clearActions();
    }

    @Override public boolean touchDown(int x, int y, int pointer, int button) {
        viewport.unproject(point.set(x,y));
        if ((paused || finished) && restart.contains(point)) {
            reset();
            retry = true;
        } else if (!finished && pause.contains(point)) {
            reset();
            togglePause = true;
        } else if (paused || finished) return false;
        else if (movePointer < 0 && stick.contains(point)) {
            movePointer = pointer;
            updateMovement();
        } else if (attackPointer < 0 && attack.contains(point)) {
            attackPointer = pointer;
            pressed = true;
        } else if (slots[0].contains(point)) selected = 0;
        else if (slots[1].contains(point)) selected = 1;
        else if (action != null && use.contains(point)) interact = true;
        else return false;
        return true;
    }

    private void updateMovement() {
        movement.set(point.x-stick.x, point.y-stick.y);
        if (movement.len2() < 36) movement.setZero();
        else movement.nor();
    }

    @Override public boolean touchDragged(int x, int y, int pointer) {
        if (pointer != movePointer) return pointer == attackPointer;
        viewport.unproject(point.set(x,y));
        updateMovement();
        return true;
    }

    @Override public boolean touchUp(int x, int y, int pointer, int button) {
        if (pointer == attackPointer) attackPointer = -1;
        else if (pointer == movePointer) {
            movePointer = -1;
            movement.setZero();
        } else return false;
        return true;
    }

    @Override public boolean touchCancelled(int x, int y, int pointer, int button) {
        return touchUp(x,y,pointer,button);
    }

    void draw(GameSession game, GameRenderer art) {
        viewport.apply();
        finished = game.heroHp == 0 || game.roomCompleted;
        paused = game.paused;
        action = game.interaction();
        if (paused || finished) reset();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        panel(health,false);
        shapes.setColor(.25f,.84f,.72f,1);
        shapes.rect(health.x+4,health.y+5,(health.width-8)*game.heroHp/GameSession.HERO_MAX_HP,18);
        if (!finished) panel(pause,false);
        if (paused || finished) panel(restart,true);
        else {
            if (action!=null) panel(use,true);
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        batch.begin();
        label(game.heroHp+" / "+GameSession.HERO_MAX_HP,health);
        font.draw(batch,game.map.region.title+"  "+game.roomNumber+"/"+GameSession.ROOM_COUNT,health.x,health.y-8);
        batch.draw(textures.get(Art.HEART),health.x+4,health.y+2,24,24);
        if (paused) label("Играть",pause);
        else if (!finished) batch.draw(textures.get(Art.PAUSE),pause.x+10,pause.y+4,40,40);
        if (paused || finished) {
            label("Начать заново",restart);
            font.setColor(1,.79f,.40f,1);
            font.getData().setScale(HudFont.SCALE * 1.6f);
            font.draw(batch,paused ? "Пауза" : game.roomCompleted ? "Победа" : "Поражение",
                0,restart.y+157,viewport.getWorldWidth(),Align.center,false);
            font.getData().setScale(HudFont.SCALE);
            font.setColor(1,1,1,1);
            String summary = game.roomCompleted ? "Пройдено комнат: " + GameSession.ROOM_COUNT
                : game.map.region.title + " · Комната " + game.roomNumber;
            font.draw(batch,summary,0,restart.y+111,viewport.getWorldWidth(),Align.center,false);
        } else {
            disk(stick,Art.JOYSTICK_BASE);
            float knob = stick.radius*.42f;
            batch.draw(textures.get(Art.JOYSTICK_KNOB),stick.x+movement.x*stick.radius*.54f-knob,
                stick.y+movement.y*stick.radius*.54f-knob,knob*2,knob*2);
            disk(attack,Art.ATTACK_BASE);
            disk(attack,attackPointer>=0 ? Art.PRESSED_RING : Art.ATTACK_RING);
            for (int i=0;i<2;i++) {
                Rectangle s = slots[i];
                batch.draw(textures.get(Art.SLOT_BASE),s.x,s.y,s.width,s.height);
                batch.draw(textures.get(game.activeSlot==i ? Art.SLOT_ACTIVE : Art.SLOT_INACTIVE),s.x,s.y,s.width,s.height);
                icon(art.icon(game.weaponSlots[i]),s.x+s.width/2,s.y+s.height/2,s.width*.72f);
            }
            GameSession.Weapon weapon = game.weaponSlots[game.activeSlot];
            Texture symbol = weapon.labelRow<2 ? textures.get(weapon.ranged ? Art.BOW : Art.SWORD) : art.icon(weapon);
            if (weapon == GameSession.Weapon.STAFF) symbol = textures.get(Art.STAFF);
            icon(symbol,attack.x,attack.y,attack.radius*1.25f);
            font.draw(batch,weapon.title,attack.x-80,attack.y-attack.radius-7,160,Align.center,false);
            if (action!=null) {
                Art symbolId;
                String text;
                switch (action) {
                    case OPEN:
                        symbolId = Art.OPEN_CHEST;
                        text = "Открыть";
                        break;
                    case SWAP:
                        symbolId = Art.SWAP;
                        text = "Обменять";
                        break;
                    default:
                        symbolId = Art.EXIT;
                        text = "Выход";
                        break;
                }
                batch.draw(textures.get(symbolId),use.x+4,use.y+use.height/2-15,30,30);
                font.draw(batch,text,use.x+34,use.y+(use.height+font.getCapHeight())/2,
                    use.width-36,Align.center,false);
            }
        }
        batch.end();
    }

    private void icon(Texture t,float x,float y,float width) {
        float height = width*t.getHeight()/t.getWidth();
        batch.draw(t,x-width/2,y-height/2,width,height);
    }

    private void panel(Rectangle r,boolean active) {
        border(active);
        shapes.rect(r.x,r.y,r.width,r.height);
        shapes.setColor(.06f,.12f,.15f,.95f);
        shapes.rect(r.x+3,r.y+3,r.width-6,r.height-6);
    }

    private void border(boolean active) {
        if (active) shapes.setColor(1,.75f,.3f,1);
        else shapes.setColor(.36f,.55f,.52f,.8f);
    }

    private void disk(Circle c, Art art) {
        batch.draw(textures.get(art),c.x-c.radius,c.y-c.radius,2*c.radius,2*c.radius);
    }

    private void label(String text,Rectangle r) {
        font.draw(batch,text,r.x,r.y+(r.height+font.getCapHeight())/2,r.width,Align.center,false);
    }

    @Override public void dispose() {
        for (Texture texture : textures.values()) texture.dispose();
        font.dispose();
        batch.dispose();
        shapes.dispose();
    }
}

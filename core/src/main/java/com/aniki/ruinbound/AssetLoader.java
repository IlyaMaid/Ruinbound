package com.aniki.ruinbound;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import static com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest;

/** One owner per application. Request assets on the render thread outside a batch. */
final class AssetLoader implements Disposable {
    private final AssetManager manager = new AssetManager();
    private final TextureParameter pixelArt = new TextureParameter();
    private InterfaceArt ui;

    InterfaceArt ui() {
        if (ui == null) ui = new InterfaceArt(this);
        return ui;
    }

    AssetLoader() {
        pixelArt.minFilter = Nearest;
        pixelArt.magFilter = Nearest;
    }

    JsonValue json(String path) {
        return new JsonReader().parse(manager.getFileHandleResolver().resolve(path));
    }

    Texture texture(String path) {
        // Calling load again would increase the manager's reference count.
        if (!manager.isLoaded(path, Texture.class)) {
            manager.load(path, Texture.class, pixelArt);
            return manager.finishLoadingAsset(path);
        }
        return manager.get(path, Texture.class);
    }

    void unloadTexture(String path) {
        manager.unload(path);
    }

    void unloadAtlas(String path) {
        // The manager also releases the atlas page when its last reference is gone.
        manager.unload(path);
    }

    TextureRegion region(String path) {
        return new TextureRegion(texture(path));
    }

    TextureRegion[][] frames(String path, int frameWidth, int frameHeight) {
        return TextureRegion.split(texture(path), frameWidth, frameHeight);
    }

    TextureAtlas atlas(String path) {
        if (!manager.isLoaded(path, TextureAtlas.class)) {
            manager.load(path, TextureAtlas.class);
            TextureAtlas atlas = manager.finishLoadingAsset(path);
            for (Texture page : atlas.getTextures()) page.setFilter(Nearest, Nearest);
            return atlas;
        }
        return manager.get(path, TextureAtlas.class);
    }

    BitmapFont hudFont() {
        if (!manager.isLoaded(HudFont.FILE, BitmapFont.class)) {
            manager.load(HudFont.FILE, BitmapFont.class);
            BitmapFont font = manager.finishLoadingAsset(HudFont.FILE);
            HudFont.configure(font);
            return font;
        }
        return manager.get(HudFont.FILE, BitmapFont.class);
    }

    @Override public void dispose() {
        manager.dispose();
    }
}

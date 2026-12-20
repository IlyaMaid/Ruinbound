package com.aniki.ruinbound;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

/** Drawing tools shared by the world and HUD for the lifetime of GameRenderer. */
final class RenderContext implements Disposable {
    final SpriteBatch batch = new SpriteBatch();
    final ShapeRenderer shapes = new ShapeRenderer();

    void setProjection(Matrix4 projection) {
        batch.setProjectionMatrix(projection);
        shapes.setProjectionMatrix(projection);
    }

    void beginShapes() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
    }

    void endShapes() {
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override public void dispose() {
        batch.dispose();
        shapes.dispose();
    }
}

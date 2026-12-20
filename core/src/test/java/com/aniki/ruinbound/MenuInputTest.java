package com.aniki.ruinbound;

import com.badlogic.gdx.Input;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.aniki.ruinbound.MenuInput.Action.*;
import static org.junit.jupiter.api.Assertions.*;

class MenuInputTest {
    private final MenuInput input = new MenuInput();

    @BeforeEach
    void openMainMenu() {
        input.resize(640, 480, 0, 0, 0, 0);
        input.open(48, NEW_GAME, CONTROLS, ABOUT, EXIT);
    }

    @Test
    void hoverAndPressFeedbackFollowTheOriginalHitArea() {
        assertTrue(input.mouseMoved(320, 256));
        assertEquals(1, input.selected);
        assertFalse(input.pressed(1));
        assertFalse(input.touchDown(179, 256, 2, 0));
        assertTrue(input.touchDown(181, 256, 2, 0));
        assertTrue(input.pressed(1));
        assertTrue(input.touchUp(320, 256, 2, 0));
        assertTrue(input.pressed(1));
        assertEquals(CONTROLS, input.poll());
        assertFalse(input.pressed(1));
        input.keyDown(Input.Keys.ENTER);
        assertTrue(input.pressed(1));
        input.cancel();
        assertFalse(input.pressed(1));
    }

    @Test
    void edgeInsetsShiftBothDrawingAndHitTesting() {
        input.resize(2340, 1080, 120, 0, 0, 0);
        assertEquals(1230, input.centerX);
        assertEquals(2.25f, input.scale);
        assertFalse(input.touchDown(900, 432, 0, 0));
        assertTrue(input.touchDown(1230, 432, 0, 0));
        input.touchUp(1230, 432, 0, 0);
        assertEquals(NEW_GAME, input.poll());
    }

    @Test
    void releaseMustMatchPressAndPointer() {
        assertTrue(input.touchDown(320, 192, 3, 0));
        assertFalse(input.touchDown(320, 256, 1, 0));
        assertFalse(input.touchUp(320, 192, 1, 0));
        assertNull(input.poll());
        input.touchUp(320, 256, 3, 0);
        assertNull(input.poll());
    }

    @Test
    void cancellationAndResizeDiscardPendingGesture() {
        input.touchDown(320, 192, 0, 0);
        assertTrue(input.touchCancelled(320, 192, 0, 0));
        assertFalse(input.touchUp(320, 192, 0, 0));
        input.touchDown(320, 192, 1, 0);
        input.resize(480, 640, 0, 0, 80, 40);
        assertFalse(input.touchUp(320, 192, 1, 0));
        assertNull(input.poll());
    }

    @Test
    void firstActionWinsAndCannotCarryOverToNextScreen() {
        input.keyDown(Input.Keys.DOWN);
        input.keyDown(Input.Keys.ENTER);
        assertFalse(input.keyDown(Input.Keys.ENTER));
        assertFalse(input.touchDown(320, 192, 1, 0));
        assertEquals(CONTROLS, input.poll());
        input.open(-185, BACK);
        assertNull(input.poll());
        assertFalse(input.touchUp(320, 425, 1, 0));
        assertNull(input.poll());
    }

    @Test
    void mouseHoverAndKeyboardShareSelection() {
        input.mouseMoved(320, 320);
        input.keyDown(Input.Keys.ENTER);
        assertEquals(ABOUT, input.poll());
        input.keyDown(Input.Keys.DOWN);
        input.keyDown(Input.Keys.DOWN);
        input.keyDown(Input.Keys.SPACE);
        assertEquals(NEW_GAME, input.poll());
    }

    @Test
    void backAndRestartRespectCurrentOverlay() {
        input.open(-185, BACK);
        input.keyDown(Input.Keys.BACK);
        assertEquals(BACK, input.poll());
        input.open(16, RESUME, RESTART, MAIN_MENU);
        input.keyDown(Input.Keys.BACK);
        assertEquals(RESUME, input.poll());
        input.keyDown(Input.Keys.R);
        assertEquals(RESTART, input.poll());
        input.open(-6, RETRY, MAIN_MENU);
        input.keyDown(Input.Keys.R);
        assertEquals(RETRY, input.poll());
        input.keyDown(Input.Keys.ESCAPE);
        assertEquals(MAIN_MENU, input.poll());
    }
}

package com.aniki.ruinbound;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.TextureAtlasData;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class InterfaceArtTest {
    @Test
    void allWeaponsHaveIconsAndReadableNames() {
        FileHandle root = new FileHandle("../assets/ui95");
        TextureAtlasData atlas = new TextureAtlasData(root.child("interface.atlas"), root, false);
        assertEquals(1, atlas.getPages().size);
        Set<String> icons = new HashSet<>();
        for (TextureAtlasData.Region region : atlas.getRegions()) assertTrue(icons.add(region.name));
        BitmapFontData font = new BitmapFontData(new FileHandle("../assets/" + HudFont.FILE), false);
        for (Weapon weapon : Weapon.values()) {
            assertTrue(icons.contains(weapon.spriteName), weapon.spriteName);
            checkText(font, weapon.title);
        }
        for (MenuInput.Action action : MenuInput.Action.values()) checkText(font, action.label);
        for (EnemyType type : EnemyType.values()) checkText(font, type.title);
        checkText(font, "0123456789/Ёё · —");
        for (char c = 'А'; c <= 'я'; c++) assertNotNull(font.getGlyph(c), String.valueOf(c));
    }

    private static void checkText(BitmapFontData font, String text) {
        for (char c : text.toCharArray()) assertNotNull(font.getGlyph(c), text);
    }
}

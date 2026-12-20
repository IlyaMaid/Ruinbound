package com.aniki.ruinbound;

/** Hand-placed accents only. Coordinates never enter the obstacle or spawn lists. */
final class RoomDecorations {
    private RoomDecorations() {}

    static boolean weathered(int id, int x, int y, boolean rim) {
        switch (id) {
            case 1: return rim && (x + y) % 3 != 1;
            case 2: return x + y < 4 || x + y > 7;
            case 3: return rim || (x % 6 == 3 && y % 4 < 2);
            case 4: return rim || x == 1 || x == 8;
            case 5: return x < 2 || x > 7;
            case 6: return rim && (x % 4 < 2 || y % 3 == 0);
            case 7: return (x + y) % 5 == 0 || (rim && y > 3);
            case 8: return rim || x == 0 || x == 9;
            case 9: return rim && x % 2 == 0;
            case 10: return x == 2 || x == 9;
            case 11: return y % 4 == 2 && x != 6;
            case 12: return rim && y % 2 == 1;
            default: throw new IllegalArgumentException("Unknown room " + id);
        }
    }

    static void arrange(RoomTiles t, RoomDefinition map) {
        switch (map.region) {
            case RUINS: RuinsVegetation.place(t, map.id); break;
            case CRYPT: crypt(t, map.id); break;
            case CASTLE: castle(t, map.id); break;
        }
        if (map.id == 4 || map.id == 8) {
            t.floorDetail("seal", t.width / 2, 212);
        } else if (map.id <= 7) {
            t.floorDetail("crack0", 110 + map.id * 46, 118);
            t.floorDetail("crack1", t.width - 136 - map.id * 20, t.height - 186);
            t.floorDetail("crack2", t.width / 2 - 84, t.height / 2 + 28);
        }
    }

    private static void crypt(RoomTiles t, int id) {
        int w = t.width, h = t.height;
        for (int x : new int[]{32, w - 32}) {
            t.wall("pilaster", x, h - 64, false);
            t.wall("pilaster", x, 0, false);
        }
        switch (id) {
            case 5:
                for (int x : new int[]{126, w - 126}) {
                    t.wall("sarcophagus", x, h - 96, false);
                    t.wall("stone", x, 12, false);
                }
                lamp(t, 32, 222);
                lamp(t, w - 32, 222);
                t.floorDetail("bones", 210, 94);
                t.floorDetail("blight", w - 96, 358);
                break;
            case 6:
                for (int x : new int[]{108, 188, w - 188, w - 108}) t.wall("stone", x, h - 60, false);
                lamp(t, 306, h - 104);
                lamp(t, w - 306, h - 104);
                t.wall("sarcophagus", 32, 132, false);
                t.wall("sarcophagus", w - 32, 132, false);
                t.floorDetail("blight", 96, 82);
                t.floorDetail("blight", w - 108, 416);
                t.floorDetail("bones", w - 136, 122);
                break;
            case 7:
                for (int y : new int[]{178, 422}) {
                    t.wall("sarcophagus", 32, y, false);
                    t.wall("sarcophagus", w - 32, y, false);
                }
                lamp(t, 32, 300);
                lamp(t, w - 32, 300);
                t.wall("altar", 178, h - 72, false);
                t.wall("altar", w - 178, h - 72, false);
                t.floorDetail("bones", 132, 540);
                t.floorDetail("bones", w - 160, 94);
                t.floorDetail("blight", 112, 220);
                t.floorDetail("blight", w - 118, 480);
                break;
            case 8:
                for (int x : new int[]{120, w - 120}) {
                    t.wall("altar", x, h - 72, false);
                    t.floorDetail("bones", x, 94);
                    t.wall("stone", x, 6, false);
                }
                for (int x : new int[]{32, w - 32}) {
                    lamp(t, x, 152);
                    t.wall("sarcophagus", x, 288, false);
                    lamp(t, x, 410);
                }
                t.floorDetail("blight", 112, 282);
                t.floorDetail("blight", w - 112, 282);
                t.floorDetail("light", w / 2, h / 2 - 96);
                break;
            default: throw new IllegalArgumentException("Invalid crypt room " + id);
        }
    }

    private static void lamp(RoomTiles t, int x, int y) {
        t.floorDetail("light", x, y - 18);
        if (x < 64 || x > t.width - 64) t.wall("brazier", x, y, false);
        else t.prop("brazier", x, y);
    }

    private static void runner(RoomTiles t, int center, int y, int rows, int columns) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                int tile = c == 0 ? 0 : c == columns - 1 ? 3 : c == columns / 2 && r % 3 == 1 ? 2 : 1;
                t.floorDetail("rug" + tile, center + (2 * c + 1 - columns) * 32, y + r * 64);
            }
        }
    }

    private static void castle(RoomTiles t, int id) {
        int w = t.width, h = t.height;
        for (int x : new int[]{32, w - 32}) {
            t.wall("pilaster", x, 0, false);
            t.wall("pilaster", x, h - 64, false);
            for (int y = 134; y < h - 120; y += 246) {
                t.floorDetail("light", x, y - 18);
                t.wall("torch", x, y, false);
            }
        }
        for (int x : new int[]{w / 2 - 94, w / 2 + 94}) t.wall("banner", x, h - 72, false);
        switch (id) {
            case 9:
                runner(t, w / 2, 64, 7, 3);
                t.wall("rack", 148, h - 76, false);
                t.wall("rack", w - 148, h - 76, false);
                for (int x : new int[]{32, w - 32}) t.wall("shield", x, 280, false);
                break;
            case 10:
                for (int x : new int[]{160, w - 160}) {
                    runner(t, x, 112, 8, 2);
                    t.wall("books", x, h - 100, false);
                }
                t.wall("books", 32, 258, false);
                t.wall("books", w - 32, 258, false);
                t.wall("shield", w / 2, 10, false);
                break;
            case 11:
                runner(t, w / 2, 64, 9, 2);
                for (int x : new int[]{152, w - 152}) {
                    t.wall("rack", x, h - 76, false);
                    t.wall("shield", x, 10, false);
                }
                t.wall("banner", 32, 270, false);
                t.wall("banner", w - 32, 270, false);
                break;
            case 12:
                runner(t, w / 2, 64, 9, 5);
                t.floorDetail("crest", w / 2, 244);
                for (int x : new int[]{160, w - 160}) {
                    t.wall("banner", x, h - 72, false);
                    lamp(t, x, 20);
                    lamp(t, x, h - 178);
                }
                t.wall("banner", 32, 266, false);
                t.wall("banner", w - 32, 266, false);
                break;
            default: throw new IllegalArgumentException("Invalid castle room " + id);
        }
    }
}

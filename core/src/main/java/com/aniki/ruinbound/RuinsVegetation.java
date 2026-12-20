package com.aniki.ruinbound;

/** Trees grow from the outer parapet. Vines hang only from complete north wall sections. */
final class RuinsVegetation {
    private RuinsVegetation() {}

    static void place(RoomTiles t, int room) {
        int w = t.width, h = t.height;
        switch (room) {
            case 1:
                tree(t, false, h - 4, 0);
                tree(t, true, 188, 1);
                vines(t, 2, 7);
                t.wall("fallen", w - 32, h - 64, false);
                t.floorDetail("rocks", 132, 72);
                t.prop("mushroom", 88, 88);
                t.prop("fern1", w - 100, h - 104);
                t.prop("fern0", 212, 56);
                break;
            case 2:
                tree(t, true, h, 2);
                tree(t, false, 224, 1);
                vines(t, 1, 3, 6);
                t.wall("fallen", 32, 0, true);
                t.prop("fern2", w - 154, 60);
                t.prop("mushroom", w - 98, 76);
                t.floorDetail("rocks", w - 72, 196);
                t.prop("fern0", 82, h - 128);
                t.wall("pilaster", 148, h - 64, false);
                break;
            case 3:
                tree(t, false, h - 8, 1);
                tree(t, true, 224, 0);
                tree(t, false, 328, 2);
                vines(t, 2, 4, 5, 9, 12);
                t.wall("fallen", w - 32, h - 64, false);
                t.wall("fallen", 32, 0, true);
                for (int x : new int[]{188, w - 188}) {
                    t.wall("pilaster", x, h - 64, false);
                    t.floorDetail("rocks", x, 96);
                    t.prop("fern1", x - 36, 74);
                }
                t.prop("mushroom", 92, 178);
                t.prop("fern0", w - 80, 460);
                t.floorDetail("rocks", w - 95, 490);
                break;
            case 4:
                vines(t, 2, 3, 8, 9);
                for (boolean right : new boolean[]{false,true}) {
                    tree(t, right, h, 0);
                    tree(t, right, 188, 2);
                    int x = right ? w - 172 : 172;
                    t.wall("altar", x, h - 72, false);
                    t.prop("shard", x, 86);
                    t.floorDetail("light", x, 14);
                    t.floorDetail("light", x, h - 124);
                    t.prop("fern1", right ? w - 76 : 76, 254);
                    t.floorDetail("rocks", right ? w - 86 : 86, 304);
                }
                break;
            default: throw new IllegalArgumentException("Invalid ruins room " + room);
        }
    }

    private static void tree(RoomTiles t, boolean right, int top, int variant) {
        t.wall("tree" + variant, right ? t.width - 74 : 74, top - 156, right);
    }

    private static void vines(RoomTiles t, int... sections) {
        for (int section : sections) {
            t.wall("ivy" + (section % 3), section * 64 + 32, t.height - 64, false);
        }
    }
}

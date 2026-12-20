package com.aniki.ruinbound;

import com.badlogic.gdx.utils.JsonValue;

/** Shared directional frame lookup. Times are local to the artwork, in milliseconds. */
final class AnimationClip {
    private static final String[] DIRECTIONS = {"down", "left", "right", "up"};
    final JsonValue[][] frames;
    final int duration;
    private final int[] ends;
    private final int windupStart, windupEnd, activeStart, activeEnd;
    final int eventFrame;

    AnimationClip(JsonValue data) {
        ends = data.get("ms").asIntArray();
        for (int i = 1; i < ends.length; i++) ends[i] += ends[i - 1];
        duration = ends[ends.length - 1];
        frames = new JsonValue[DIRECTIONS.length][ends.length];
        for (JsonValue frame : data.get("frames")) {
            for (int d = 0; d < DIRECTIONS.length; d++) {
                if (DIRECTIONS[d].equals(frame.getString("dir"))) frames[d][frame.getInt("frame")] = frame;
            }
        }

        JsonValue event = data.get("event");
        eventFrame = event.isNull() ? 0 : event.getInt("frame");
        activeStart = eventFrame == 0 ? 0 : ends[eventFrame - 1];
        JsonValue phases = data.get("phases");
        if (phases == null) {
            // Warden also has standalone bow preparation and release clips.
            windupStart = 0;
            windupEnd = eventFrame == 0 ? duration : activeStart;
            activeEnd = duration;
        } else {
            JsonValue windup = phases.get("windup"), active = phases.get("active");
            if (eventFrame != active.getInt(0) || eventFrame != windup.getInt(1) + 1) {
                throw new IllegalArgumentException("Invalid event boundary in " + data.getString("body"));
            }
            int first = windup.getInt(0);
            windupStart = first == 0 ? 0 : ends[first - 1];
            windupEnd = activeStart;
            activeEnd = ends[active.getInt(1)];
        }
    }

    int index(float ms) {
        int i = 0;
        while (i + 1 < ends.length && ms >= ends[i]) i++;
        return i;
    }

    int attackIndex(boolean active, float progress) {
        int start = active ? activeStart : windupStart;
        int end = active ? activeEnd : windupEnd;
        return index(Math.min(end - 1, start + Math.max(0, progress) * (end - start)));
    }
}

package io.github.adlerauge.workshop.model;

import java.util.List;

public record WorkshopSnapshot(List<BulbSnapshot> bulbs,
                               int elfCount,
                               int lettersWaiting,
                               SleighSnapshot sleigh) {
    // Compact constructor to guarantee immutability
    public WorkshopSnapshot {
        bulbs = List.copyOf(bulbs);
    }
}

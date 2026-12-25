package io.github.adlerauge.workshop.model;

import java.util.List;

public record WorkshopStats(
        int totalDelivered,
        int sleighTrips,
        long elapsedMillis,
        List<Integer> giftsPerElf
) {
    public WorkshopStats {
        giftsPerElf = List.copyOf(giftsPerElf);
    }
}
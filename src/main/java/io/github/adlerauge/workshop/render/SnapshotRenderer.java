package io.github.adlerauge.workshop.render;

import io.github.adlerauge.workshop.model.WorkshopSnapshot;

public interface SnapshotRenderer {
    String render(WorkshopSnapshot snapshot);
}
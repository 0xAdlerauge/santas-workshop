package io.github.adlerauge.workshop.model;

public record BulbSnapshot(int row,
                           int col,
                           boolean on,
                           BulbColor color) {

}

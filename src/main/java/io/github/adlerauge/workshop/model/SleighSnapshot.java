package io.github.adlerauge.workshop.model;

public record SleighSnapshot(int loaded,
                             int capacity,
                             int delivered,
                             boolean flying,
                             int flightFrame) {
}

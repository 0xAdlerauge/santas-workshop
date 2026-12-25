package io.github.adlerauge.workshop.render;

import io.github.adlerauge.workshop.AnsiColors;
import io.github.adlerauge.workshop.model.BulbColor;
import io.github.adlerauge.workshop.model.BulbSnapshot;
import io.github.adlerauge.workshop.model.SleighSnapshot;
import io.github.adlerauge.workshop.model.WorkshopSnapshot;

import java.util.HashMap;
import java.util.Map;

public class AnsiRenderer implements SnapshotRenderer {

    private final int treeHeight;

    public AnsiRenderer() {
        this(8);
    }

    public AnsiRenderer(int treeHeight) {
        this.treeHeight = treeHeight;
    }

    @Override
    public String render(WorkshopSnapshot snapshot) {
        StringBuilder sb = new StringBuilder();

        // Index bulbs by "row:col" for fast lookup while drawing the tree
        Map<String, BulbSnapshot> bulbMap = new HashMap<>();
        for (BulbSnapshot b : snapshot.bulbs()) {
            bulbMap.put(b.row() + ":" + b.col(), b);
        }

        // 1. Star on top
        sb.append(" ".repeat(treeHeight - 1))
                .append(AnsiColors.BRIGHT_YELLOW).append("★").append(AnsiColors.RESET).append("\n");

        // 2. Tree foliage
        for (int row = 0; row < treeHeight; row++) {
            int spaces = treeHeight - row - 1;
            int stars = row * 2 + 1;

            sb.append(" ".repeat(spaces)).append(AnsiColors.GREEN);
            for (int col = 0; col < stars; col++) {
                BulbSnapshot bulb = bulbMap.get(row + ":" + col);
                if (bulb != null && bulb.on()) {
                    sb.append(toAnsi(bulb.color())).append("o").append(AnsiColors.GREEN);
                } else {
                    sb.append("*");
                }
            }
            sb.append(AnsiColors.RESET).append("\n");
        }

        // 3. Trunk
        for (int i = 0; i < 2; i++) {
            sb.append(" ".repeat(treeHeight - 2))
                    .append(AnsiColors.BROWN).append("|||").append(AnsiColors.RESET).append("\n");
        }

        // 4. Workshop stats & sleigh
        SleighSnapshot sleigh = snapshot.sleigh();
        sb.append("\n")
                .append(String.format("Elves: %d | Letters waiting: %d%n",
                        snapshot.elfCount(), snapshot.lettersWaiting()))
                .append(AnsiColors.CYAN)
                .append(String.format("Sleigh: [%d/%d] | Delivered: %d",
                        sleigh.loaded(), sleigh.capacity(), sleigh.delivered()))
                .append(AnsiColors.RESET).append("\n");

        if (sleigh.flying()) {
            sb.append(" ".repeat(Math.max(0, sleigh.flightFrame()) * 2))
                    .append(AnsiColors.BRIGHT_YELLOW).append("🎅🦌=🛷>>>")
                    .append(AnsiColors.RESET).append("\n");
        } else {
            sb.append(AnsiColors.BROWN).append("[Workshop dock: loading...]")
                    .append(AnsiColors.RESET).append("\n");
        }

        return sb.toString();
    }

    private String toAnsi(BulbColor color) {
        return switch (color) {
            case RED -> AnsiColors.RED;
            case YELLOW -> AnsiColors.BRIGHT_YELLOW;
            case CYAN -> AnsiColors.CYAN;
            case MAGENTA -> AnsiColors.MAGENTA;
        };
    }
}
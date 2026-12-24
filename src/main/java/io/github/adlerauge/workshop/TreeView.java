package io.github.adlerauge.workshop;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class TreeView {

    private final int height;
    private final Map<String, Bulb> bulbs = new HashMap<>();

    public TreeView() {
        this(8); // Default height: 8 tiers
    }

    public TreeView(int height) {
        if (height < 3) {
            throw new IllegalArgumentException("Tree height must be at least 3");
        }
        this.height = height;
        initBulbs();
    }

    private void initBulbs() {
        for (int row = 0; row < height; row++) {
            int stars = row * 2 + 1;
            for (int col = 0; col < stars; col++) {
                if (isBulbPosition(row, col, stars)) {
                    bulbs.put(key(row, col), new Bulb());
                }
            }
        }
    }

    private boolean isBulbPosition(int row, int col, int stars) {
        return col > 0 && col < stars - 1 && (row + col) % 4 == 0;
    }

    private String key(int row, int col) {
        return row + ":" + col;
    }

    public Collection<Bulb> getBulbs() {
        return bulbs.values();
    }

    public String render() {
        StringBuilder sb = new StringBuilder();

        // 1. Star on top
        appendSpaces(sb, height - 1);
        sb.append(AnsiColors.BRIGHT_YELLOW).append("★").append(AnsiColors.RESET).append("\n");

        // 2. Tree foliage (tiers)
        for (int row = 0; row < height; row++) {
            int spaces = height - row - 1;
            int stars = row * 2 + 1;

            appendSpaces(sb, spaces);
            sb.append(AnsiColors.GREEN);
            for (int col = 0; col < stars; col++) {
                Bulb bulb = bulbs.get(key(row, col));
                if (bulb != null) {
                    sb.append(bulb.renderChar());
                } else {
                    sb.append("*");
                }
            }
            sb.append(AnsiColors.RESET).append("\n");
        }

        // 3. Centered trunk
        for (int i = 0; i < 2; i++) {
            appendSpaces(sb, height - 2);
            sb.append(AnsiColors.BROWN).append("|||").append(AnsiColors.RESET).append("\n");
        }

        return sb.toString();
    }

    private void appendSpaces(StringBuilder sb, int count) {
        sb.append(" ".repeat(Math.max(0, count)));
    }
}
package io.github.adlerauge.workshop;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Bulb {

    private static final List<String> PALETTE = List.of(
            AnsiColors.RED,
            AnsiColors.BRIGHT_YELLOW,
            AnsiColors.CYAN,
            AnsiColors.MAGENTA
    );

    // Volatile guarantees visibility between the bulb's virtual thread and the renderer thread
    private volatile boolean on = true;
    private volatile String color = AnsiColors.RED;

    public void updateRandomly() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        on = rng.nextBoolean();
        if (on) {
            color = PALETTE.get(rng.nextInt(PALETTE.size()));
        }
    }

    public String renderChar() {
        return on ? color + "o" + AnsiColors.GREEN : "*";
    }

    public boolean isOn() {
        return on;
    }

    public String getColor() {
        return color;
    }
}
package io.github.adlerauge.workshop;

import java.util.concurrent.atomic.AtomicInteger;

public class Sleigh {

    private final int capacity;
    private final AtomicInteger loadedGifts = new AtomicInteger(0);
    private final AtomicInteger deliveredGifts = new AtomicInteger(0);
    private volatile boolean flying = false;
    private volatile int flightFrame = 0;

    public Sleigh(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Sleigh capacity must be at least 1");
        }
        this.capacity = capacity;
    }

    public synchronized void loadGift() {
        loadedGifts.incrementAndGet();
        if (loadedGifts.get() >= capacity) {
            dispatch();
        }
    }

    private void dispatch() {
        flying = true;
        flightFrame = 0;
        deliveredGifts.addAndGet(loadedGifts.getAndSet(0));
    }

    public void advanceAnimation() {
        if (flying) {
            flightFrame++;
            if (flightFrame > 12) {
                flying = false;
                flightFrame = 0;
            }
        }
    }

    public int getCapacity() {
        return capacity;
    }

    public int getLoadedGifts() {
        return loadedGifts.get();
    }

    public int getDeliveredGifts() {
        return deliveredGifts.get();
    }

    public boolean isFlying() {
        return flying;
    }

    public String renderStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append(AnsiColors.CYAN)
                .append(String.format("Sleigh: [%d/%d] | Delivered: %d",
                        loadedGifts.get(), capacity, deliveredGifts.get()))
                .append(AnsiColors.RESET)
                .append("\n");

        if (flying) {
            sb.append(" ".repeat(flightFrame * 2))
                    .append(AnsiColors.BRIGHT_YELLOW)
                    .append("🎅🦌=🛷>>>")
                    .append(AnsiColors.RESET)
                    .append("\n");
        } else {
            sb.append(AnsiColors.BROWN)
                    .append("[Workshop dock: loading...]")
                    .append(AnsiColors.RESET)
                    .append("\n");
        }
        return sb.toString();
    }
}
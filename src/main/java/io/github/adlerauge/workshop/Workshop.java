package io.github.adlerauge.workshop;

import io.github.adlerauge.workshop.model.BulbColor;
import io.github.adlerauge.workshop.model.BulbSnapshot;
import io.github.adlerauge.workshop.model.SleighSnapshot;
import io.github.adlerauge.workshop.model.WorkshopSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class Workshop {

    private static final BulbColor[] COLORS = BulbColor.values();

    private final int treeHeight;
    private final int elfCount;
    private final int sleighCapacity;

    private final BlockingQueue<String> letterQueue = new LinkedBlockingQueue<>(50);
    private final List<BulbState> bulbs = new ArrayList<>();
    private final List<Thread> workerThreads = new ArrayList<>();

    // Sleigh state protected by 'sleighLock' so every read/write is atomic as a group
    private final Object sleighLock = new Object();
    private int loadedGifts = 0;
    private int deliveredGifts = 0;
    private boolean flying = false;
    private int flightFrame = 0;

    private volatile boolean running = false;

    public Workshop(int treeHeight, int elfCount, int sleighCapacity) {
        this.treeHeight = treeHeight;
        this.elfCount = Math.max(1, elfCount);
        this.sleighCapacity = Math.max(1, sleighCapacity);
        initBulbs();
    }

    private void initBulbs() {
        for (int row = 0; row < treeHeight; row++) {
            int stars = row * 2 + 1;
            for (int col = 0; col < stars; col++) {
                if (col > 0 && col < stars - 1 && (row + col) % 4 == 0) {
                    bulbs.add(new BulbState(row, col));
                }
            }
        }
    }

    public synchronized void start() {
        if (running) return;
        running = true;

        // 1. Bulbs (virtual threads)
        for (BulbState bulb : bulbs) {
            workerThreads.add(Thread.ofVirtual().start(() -> {
                while (running && !Thread.currentThread().isInterrupted()) {
                    bulb.randomize();
                    sleepQuietly(ThreadLocalRandom.current().nextLong(200, 800));
                }
            }));
        }

        // 2. Letter producer (virtual thread)
        workerThreads.add(Thread.ofVirtual().start(() -> {
            int id = 1;
            while (running && !Thread.currentThread().isInterrupted()) {
                try {
                    letterQueue.put("Letter #" + id++);
                    sleepQuietly(ThreadLocalRandom.current().nextLong(150, 400));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }));

        // 3. Elves (consumer virtual threads)
        for (int i = 0; i < elfCount; i++) {
            workerThreads.add(Thread.ofVirtual().start(() -> {
                while (running && !Thread.currentThread().isInterrupted()) {
                    try {
                        letterQueue.take();
                        sleepQuietly(ThreadLocalRandom.current().nextLong(400, 900));
                        loadGift();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }));
        }
    }

    private void loadGift() {
        synchronized (sleighLock) {
            loadedGifts++;
            if (loadedGifts >= sleighCapacity) {
                deliveredGifts += loadedGifts;
                loadedGifts = 0;
                flying = true;
                flightFrame = 0;
            }
        }
    }

    public void advanceSleighAnimation() {
        synchronized (sleighLock) {
            if (flying) {
                flightFrame++;
                if (flightFrame > 12) {
                    flying = false;
                    flightFrame = 0;
                }
            }
        }
    }

    public WorkshopSnapshot snapshot() {
        List<BulbSnapshot> bulbSnapshots = new ArrayList<>(bulbs.size());
        for (BulbState b : bulbs) {
            bulbSnapshots.add(b.toSnapshot());
        }

        SleighSnapshot sleighSnapshot;
        synchronized (sleighLock) {
            sleighSnapshot = new SleighSnapshot(
                    loadedGifts, sleighCapacity, deliveredGifts, flying, flightFrame
            );
        }

        return new WorkshopSnapshot(bulbSnapshots, elfCount, letterQueue.size(), sleighSnapshot);
    }

    public synchronized void stop() {
        running = false;
        for (Thread t : workerThreads) {
            t.interrupt();
        }
        for (Thread t : workerThreads) {
            try {
                t.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        workerThreads.clear();
    }

    private void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Immutable snapshot-friendly internal state for each bulb
    private static class BulbState {
        private final int row;
        private final int col;
        private BulbSnapshot current;

        BulbState(int row, int col) {
            this.row = row;
            this.col = col;
            this.current = new BulbSnapshot(row, col, true, BulbColor.RED);
        }

        synchronized void randomize() {
            ThreadLocalRandom rng = ThreadLocalRandom.current();
            boolean on = rng.nextBoolean();
            BulbColor color = on ? COLORS[rng.nextInt(COLORS.length)] : current.color();
            current = new BulbSnapshot(row, col, on, color);
        }

        synchronized BulbSnapshot toSnapshot() {
            return current;
        }
    }
}
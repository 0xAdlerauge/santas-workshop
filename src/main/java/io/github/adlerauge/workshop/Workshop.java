package io.github.adlerauge.workshop;

import io.github.adlerauge.workshop.model.BulbColor;
import io.github.adlerauge.workshop.model.BulbSnapshot;
import io.github.adlerauge.workshop.model.SleighSnapshot;
import io.github.adlerauge.workshop.model.WorkshopSnapshot;
import io.github.adlerauge.workshop.model.WorkshopStats;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Workshop {

    private static final BulbColor[] COLORS = BulbColor.values();
    private static final String POISON_PILL = "__POISON_PILL__";

    private final int treeHeight;
    private final int elfCount;
    private final int sleighCapacity;
    private final int targetGifts; // 0 = infinite mode

    private final BlockingQueue<String> letterQueue = new LinkedBlockingQueue<>(50);
    private final List<BulbState> bulbs = new ArrayList<>();
    private final List<Thread> workerThreads = new ArrayList<>();
    private final List<AtomicInteger> giftsPerElf = new ArrayList<>();

    private final Object sleighLock = new Object();
    private int loadedGifts = 0;
    private int deliveredGifts = 0;
    private int sleighTrips = 0;
    private boolean flying = false;
    private int flightFrame = 0;

    private volatile boolean running = false;
    private volatile boolean finished = false;
    private volatile long startTimeMillis = 0;
    private volatile long endTimeMillis = 0;

    private CountDownLatch elvesDoneLatch;

    public Workshop(int treeHeight, int elfCount, int sleighCapacity) {
        this(treeHeight, elfCount, sleighCapacity, 0);
    }

    public Workshop(int treeHeight, int elfCount, int sleighCapacity, int targetGifts) {
        this.treeHeight = treeHeight;
        this.elfCount = Math.max(1, elfCount);
        this.sleighCapacity = Math.max(1, sleighCapacity);
        this.targetGifts = Math.max(0, targetGifts);
        initBulbs();
        for (int i = 0; i < this.elfCount; i++) {
            giftsPerElf.add(new AtomicInteger(0));
        }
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
        finished = false;
        startTimeMillis = System.currentTimeMillis();
        elvesDoneLatch = new CountDownLatch(elfCount);

        // 1. Bulbs (virtual threads)
        for (BulbState bulb : bulbs) {
            workerThreads.add(Thread.ofVirtual().start(() -> {
                while (running && !finished && !Thread.currentThread().isInterrupted()) {
                    bulb.randomize();
                    sleepQuietly(ThreadLocalRandom.current().nextLong(200, 800));
                }
            }));
        }

        // 2. Letter producer (virtual thread)
        workerThreads.add(Thread.ofVirtual().start(() -> {
            int id = 1;
            while (running && !Thread.currentThread().isInterrupted()) {
                if (targetGifts > 0 && id > targetGifts) {
                    // Send one poison pill per elf so every consumer exits cleanly
                    for (int i = 0; i < elfCount; i++) {
                        try {
                            letterQueue.put(POISON_PILL);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                    break;
                }
                try {
                    letterQueue.put("Letter #" + id++);
                    sleepQuietly(ThreadLocalRandom.current().nextLong(300, 700));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }));

        // 3. Elves (consumer virtual threads)
        for (int i = 0; i < elfCount; i++) {
            final int elfIndex = i;
            workerThreads.add(Thread.ofVirtual().start(() -> {
                try {
                    while (running && !Thread.currentThread().isInterrupted()) {
                        String letter = letterQueue.take();
                        if (POISON_PILL.equals(letter)) {
                            break; // No more work for this elf
                        }
                        sleepQuietly(ThreadLocalRandom.current().nextLong(800, 1500));
                        loadGift(elfIndex);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    elvesDoneLatch.countDown();
                }
            }));
        }

        // 4. Watcher thread: when all elves finish, dispatch remaining gifts and mark finished
        if (targetGifts > 0) {
            workerThreads.add(Thread.ofVirtual().start(() -> {
                try {
                    elvesDoneLatch.await();
                    dispatchRemaining();
                    endTimeMillis = System.currentTimeMillis();
                    finished = true;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
    }

    private void loadGift(int elfIndex) {
        giftsPerElf.get(elfIndex).incrementAndGet();
        synchronized (sleighLock) {
            loadedGifts++;
            if (loadedGifts >= sleighCapacity) {
                dispatchLocked();
            }
        }
    }

    private void dispatchRemaining() {
        synchronized (sleighLock) {
            if (loadedGifts > 0) {
                dispatchLocked();
            }
        }
    }

    private void dispatchLocked() {
        deliveredGifts += loadedGifts;
        loadedGifts = 0;
        sleighTrips++;
        flying = true;
        flightFrame = 0;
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

    public boolean isFinished() {
        return finished;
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

    public WorkshopStats getStats() {
        long end = endTimeMillis > 0 ? endTimeMillis : System.currentTimeMillis();
        long elapsed = startTimeMillis > 0 ? end - startTimeMillis : 0;

        List<Integer> perElf = new ArrayList<>(elfCount);
        for (AtomicInteger count : giftsPerElf) {
            perElf.add(count.get());
        }

        synchronized (sleighLock) {
            return new WorkshopStats(deliveredGifts, sleighTrips, elapsed, perElf);
        }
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
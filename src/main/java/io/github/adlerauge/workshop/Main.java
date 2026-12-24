package io.github.adlerauge.workshop;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class Main {

    private static final String CLEAR_SCREEN = "\u001B[H\u001B[2J";

    public static void main(String[] args) throws InterruptedException {
        int elfCount = parseElfCount(args);
        TreeView tree = new TreeView(8);
        Sleigh sleigh = new Sleigh(5);
        BlockingQueue<String> letterQueue = new LinkedBlockingQueue<>(50);

        List<Thread> workerThreads = new ArrayList<>();

        // 1. Start one virtual thread per bulb
        for (Bulb bulb : tree.getBulbs()) {
            workerThreads.add(Thread.ofVirtual().start(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    bulb.updateRandomly();
                    try {
                        Thread.sleep(ThreadLocalRandom.current().nextLong(200, 800));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }));
        }

        // 2. Letter producer (virtual thread)
        workerThreads.add(Thread.ofVirtual().start(() -> {
            int letterId = 1;
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    letterQueue.put("Letter #" + letterId++);
                    Thread.sleep(ThreadLocalRandom.current().nextLong(150, 400));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }));

        // 3. Elves (consumer virtual threads)
        for (int i = 0; i < elfCount; i++) {
            workerThreads.add(Thread.ofVirtual().start(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        letterQueue.take(); // Blocks cleanly when queue is empty
                        Thread.sleep(ThreadLocalRandom.current().nextLong(400, 900));
                        sleigh.loadGift();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }));
        }

        // Graceful shutdown on Ctrl+C
        Thread mainThread = Thread.currentThread();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            workerThreads.forEach(Thread::interrupt);
            mainThread.interrupt();
        }));

        // Single renderer loop (ADR-001): only this thread writes to stdout
        while (!Thread.currentThread().isInterrupted()) {
            sleigh.advanceAnimation();
            String frame = CLEAR_SCREEN
                    + tree.render()
                    + "\n"
                    + String.format("Elves: %d | Letters waiting: %d%n", elfCount, letterQueue.size())
                    + sleigh.renderStatus();
            System.out.print(frame);
            System.out.flush();

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        for (Thread t : workerThreads) {
            t.join(500);
        }
        System.out.println(AnsiColors.RESET + "\nWorkshop closed. Total delivered: " + sleigh.getDeliveredGifts());
    }

    private static int parseElfCount(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if ("--elves".equals(args[i])) {
                try {
                    return Math.max(1, Integer.parseInt(args[i + 1]));
                } catch (NumberFormatException ignored) {
                    // Fall back to default
                }
            }
        }
        return 4;
    }
}
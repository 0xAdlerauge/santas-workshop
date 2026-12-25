package io.github.adlerauge.workshop;

import io.github.adlerauge.workshop.web.WebServer;

import java.io.IOException;

public class WebMain {

    public static void main(String[] args) throws IOException, InterruptedException {
        int elves = parseArg(args, "--elves", 4);
        int gifts = parseArg(args, "--gifts", 80);
        int port = parseArg(args, "--port", 8080);

        Workshop workshop = new Workshop(8, elves, 5, gifts);
        WebServer server = new WebServer(port, workshop);

        workshop.start();
        server.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
            workshop.stop();
        }));

        // Keep main thread alive
        Thread.currentThread().join();
    }

    private static int parseArg(String[] args, String flag, int defaultValue) {
        for (int i = 0; i < args.length - 1; i++) {
            if (flag.equals(args[i])) {
                try {
                    return Math.max(1, Integer.parseInt(args[i + 1]));
                } catch (NumberFormatException ignored) {}
            }
        }
        return defaultValue;
    }
}
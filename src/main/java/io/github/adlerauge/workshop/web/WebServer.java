package io.github.adlerauge.workshop.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.adlerauge.workshop.Workshop;
import io.github.adlerauge.workshop.model.WorkshopStats;
import io.github.adlerauge.workshop.render.JsonRenderer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;

public class WebServer {

    private final int port;
    private final Workshop workshop;
    private final JsonRenderer jsonRenderer = new JsonRenderer();
    private final List<OutputStream> clients = new CopyOnWriteArrayList<>();

    private HttpServer server;
    private volatile boolean running = false;

    public WebServer(int port, Workshop workshop) {
        this.port = port;
        this.workshop = workshop;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        // Use Java 21 virtual threads for incoming HTTP connections
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());

        server.createContext("/", this::handleIndex);
        server.createContext("/events", this::handleSse);

        server.start();
        running = true;

        // Single broadcaster loop: sends a snapshot to all clients every ~100 ms
        Thread.ofVirtual().start(this::broadcastLoop);
        System.out.println("Santa's Workshop Web running at http://localhost:" + port);
    }

    private void handleIndex(HttpExchange exchange) throws IOException {
        Path indexPath = Path.of("src/main/resources/web/index.html");
        byte[] content;
        if (Files.exists(indexPath)) {
            content = Files.readAllBytes(indexPath);
        } else {
            content = "<h1>Santa's Workshop</h1><p>index.html not found yet.</p>"
                    .getBytes(StandardCharsets.UTF_8);
        }

        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, content.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(content);
        }
    }

    private void handleSse(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "text/event-stream; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.getResponseHeaders().set("Connection", "keep-alive");
        exchange.sendResponseHeaders(200, 0); // 0 = chunked streaming

        OutputStream os = exchange.getResponseBody();
        clients.add(os);

        // If workshop already finished before this client joined, send stats immediately
        if (workshop.isFinished()) {
            sendEvent(os, "done", statsToJson(workshop.getStats()));
            clients.remove(os);
            os.close();
        }
    }

    private void broadcastLoop() {
        while (running) {
            workshop.advanceSleighAnimation();
            String json = jsonRenderer.render(workshop.snapshot());
            broadcast("update", json);

            if (workshop.isFinished()) {
                String statsJson = statsToJson(workshop.getStats());
                broadcast("done", statsJson);
                closeAllClients();
                break;
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void broadcast(String eventName, String data) {
        for (OutputStream os : clients) {
            if (!sendEvent(os, eventName, data)) {
                clients.remove(os);
                try {
                    os.close();
                } catch (IOException ignored) {}
            }
        }
    }

    private boolean sendEvent(OutputStream os, String eventName, String data) {
        try {
            String message = "event: " + eventName + "\ndata: " + data + "\n\n";
            os.write(message.getBytes(StandardCharsets.UTF_8));
            os.flush();
            return true;
        } catch (IOException e) {
            return false; // Client disconnected
        }
    }

    private void closeAllClients() {
        for (OutputStream os : clients) {
            try {
                os.close();
            } catch (IOException ignored) {}
        }
        clients.clear();
    }

    private String statsToJson(WorkshopStats stats) {
        StringBuilder sb = new StringBuilder();
        sb.append("{")
                .append("\"totalDelivered\":").append(stats.totalDelivered()).append(",")
                .append("\"sleighTrips\":").append(stats.sleighTrips()).append(",")
                .append("\"elapsedMillis\":").append(stats.elapsedMillis()).append(",")
                .append("\"giftsPerElf\":").append(stats.giftsPerElf())
                .append("}");
        return sb.toString();
    }

    public void stop() {
        running = false;
        closeAllClients();
        if (server != null) {
            server.stop(0);
        }
    }
}
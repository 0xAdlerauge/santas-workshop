# ADR-002: Server-Sent Events (SSE) over WebSockets for Live Web Delivery

## Status
Accepted

## Context
To stream live simulation state (`WorkshopSnapshot`) to web browsers without adding external frameworks (such as Spring Boot or Jetty), we needed a lightweight, unidirectional real-time transport over JDK 21's built-in `com.sun.net.httpserver.HttpServer`.

## Decision
Use **Server-Sent Events (SSE)** (`text/event-stream`) over standard HTTP.

## Rationale
- **Unidirectional fit:** The browser only receives state updates (`update`) and final stats (`done`); it does not need to send high-frequency binary messages back to the server.
- **Zero dependencies:** Works natively with `HttpServer` and the browser's built-in `EventSource` API.
- **Built-in reconnection:** `EventSource` handles automatic reconnects on transient network drops.
- **Simplicity:** No WebSocket handshake/framing code or extra third-party libraries to maintain.

## Consequences
- Clients joining mid-simulation receive the next scheduled snapshot immediately; clients joining after completion immediately receive the `done` event with `WorkshopStats`.
- Disconnected clients are detected on write failure (`IOException`) and evicted from the `CopyOnWriteArrayList`.
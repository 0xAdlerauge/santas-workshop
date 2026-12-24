# ADR-001: Single Renderer Thread for Terminal Output

## Status
Accepted

## Context
Multiple virtual threads (bulbs, letter producer, elves) update state concurrently.
If each thread wrote directly to `System.out`, ANSI escape sequences and lines would interleave and corrupt the terminal output.

## Decision
Use a **single renderer loop** on the main thread that refreshes the screen every ~100 ms by reading thread-safe shared state (`volatile`, `AtomicInteger`, `BlockingQueue`). Worker threads never write to stdout.

## Alternatives Considered
- **Synchronized print calls per thread:** simpler at first, but causes contention, flickering, and uneven frame updates.

## Consequences
- Clean, tear-free frames.
- Slightly higher memory usage to build the frame `String` before printing once per tick.
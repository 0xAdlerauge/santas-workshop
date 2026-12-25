# Santa's Workshop

<p align="center">
  <img src="santa.gif" alt="Retro Santa" width="180" />
</p>

Small Java 21 terminal simulation built with **zero frameworks** (JDK + JUnit 5 only) to practice concurrency primitives, virtual threads, and clean shutdown.

## Features

- **ASCII Christmas tree** with ANSI colors; each bulb runs on its own **virtual thread**.
- **Producer-consumer workflow** using a `BlockingQueue` of children's letters consumed by virtual-thread elves.
- **Sleigh dispatch and animation** using `AtomicInteger` for thread-safe counters.
- **Single renderer thread** (see [ADR-001](docs/adr/001-single-renderer-thread.md)) to avoid garbled terminal output.
- **Graceful shutdown** on `Ctrl+C` via shutdown hooks and thread interruption.
- **Optional CLI argument** `--elves N` to scale the number of elves.

## Run

```bash
mvn test
mvn compile
java -cp target/classes io.github.adlerauge.workshop.Main --elves 8
```

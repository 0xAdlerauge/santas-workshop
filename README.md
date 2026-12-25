# Santa's Workshop 
<p align="center">
  <img src="santa.gif" alt="Retro Santa" width="180" />
</p>
Small Java 21 terminal simulation built with **zero frameworks** (JDK + JUnit 5 only) to practice concurrency primitives, virtual threads, and clean shutdown.

## Features
- **ASCII Christmas Tree** with ANSI colors; each bulb runs on its own **virtual thread**.
- **Producer-Consumer workflow** using a `BlockingQueue` for children's letters and virtual-thread elves.
- **Sleigh dispatch & animation** using `AtomicInteger` for thread-safe counters.
- **Single renderer thread** (see [ADR-001](docs/adr/001-single-renderer-thread.md)) to avoid garbled terminal output.
- **Graceful shutdown** on `Ctrl+C` via shutdown hooks and thread interruption.
- Optional CLI argument `--elves N` to scale the number of elves.

## Run
```bash
Fenced code blocks cannot be nested, so I'll use four backticks on the outer fence:

````markdown
# Santa's Workshop 

Small Java 21 terminal simulation built with **zero frameworks** (JDK + JUnit 5 only) to practice concurrency primitives, virtual threads, and clean shutdown.

## Features
- **ASCII Christmas Tree** with ANSI colors; each bulb runs on its own **virtual thread**.
- **Producer-Consumer workflow** using a `BlockingQueue` for children's letters and virtual-thread elves.
- **Sleigh dispatch & animation** using `AtomicInteger` for thread-safe counters.
- **Sleigh dispatch & animation** using `AtomicInteger` for thread-safe counters.
- **Single renderer thread** (see [ADR-001](docs/adr/001-single-renderer-thread.md)) to avoid garbled terminal thread output.
- **Graceful shutdown** on `Ctrl+C` via shutdown hooks and thread interruption.
- Optional CLI argument `--elves N` to scale the number of elves.

## Run
```bash
mvn test
mvn compile
java -cp target/classes io.github.adlerauge.workshop.Main --elves 8

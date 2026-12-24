package io.github.adlerauge.workshop;

public final class AnsiColors {

    public static final String RESET = "\u001B[0m";
    public static final String GREEN = "\u001B[32m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BROWN = "\u001B[33m"; // Dark yellow (renders as brown in most terminals)
    public static final String RED = "\u001B[31m";
    public static final String CYAN = "\u001B[36m";
    public static final String MAGENTA = "\u001B[35m";

    private AnsiColors() {
        // Prevent instantiation of utility class
    }
}
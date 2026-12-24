package io.github.adlerauge.workshop;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TreeViewTest {

    @Test
    void renderIncludesStarTrunkAndAnsiReset() {
        TreeView tree = new TreeView(5);
        String output = tree.render();

        assertNotNull(output);
        assertFalse(output.isBlank());
        assertTrue(output.contains("★"), "Tree should contain a star on top");
        assertTrue(output.contains("|||"), "Tree should contain a trunk");
        assertTrue(output.endsWith(AnsiColors.RESET + "\n"), "Output should end with ANSI reset");
    }

    @Test
    void throwsExceptionWhenHeightIsTooSmall() {
        assertThrows(IllegalArgumentException.class, () -> new TreeView(2));
    }
}
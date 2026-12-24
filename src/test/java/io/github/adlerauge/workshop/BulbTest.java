package io.github.adlerauge.workshop;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BulbTest {

    @Test
    void renderCharReturnsValidSymbol() {
        Bulb bulb = new Bulb();
        String output = bulb.renderChar();
        assertNotNull(output);
        assertTrue(output.equals("*") || output.contains("o"),
                "Bulb should render either '*' (off) or colored 'o' (on)");
    }

    @Test
    void updateRandomlyChangesStateWithoutThrowing() {
        Bulb bulb = new Bulb();
        for (int i = 0; i < 20; i++) {
            assertDoesNotThrow(bulb::updateRandomly);
        }
    }
}
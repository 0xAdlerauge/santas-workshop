package io.github.adlerauge.workshop;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SleighTest {

    @Test
    void dispatchesAndResetsWhenCapacityReached() {
        Sleigh sleigh = new Sleigh(3);
        sleigh.loadGift();
        sleigh.loadGift();
        assertEquals(2, sleigh.getLoadedGifts());
        assertEquals(0, sleigh.getDeliveredGifts());
        assertFalse(sleigh.isFlying());

        sleigh.loadGift(); // Triggers dispatch
        assertEquals(0, sleigh.getLoadedGifts());
        assertEquals(3, sleigh.getDeliveredGifts());
        assertTrue(sleigh.isFlying());
    }
}
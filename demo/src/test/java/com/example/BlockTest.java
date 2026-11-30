package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BlockTest {
    @Test
    void exposesBlockPropertiesAndCanBeBroken() {
        Block block = new Block(1, 2, "Stone", 3, true);

        assertEquals("Stone", block.getBlockType());
        assertEquals(3, block.getHardness());
        assertTrue(block.isSolid());

        block.breakBlock();

        assertFalse(block.isSolid());
    }

    @Test
    void rejectsInvalidBlockProperties() {
        assertThrows(IllegalArgumentException.class, () -> new Block(-1, 0, "Stone", 1, true));
        assertThrows(IllegalArgumentException.class, () -> new Block(0, 0, "Stone", 0, true));
        assertThrows(IllegalArgumentException.class, () -> new Block(0, 0, " ", 1, true));
        assertThrows(NullPointerException.class, () -> new Block(0, 0, null, 1, true));
    }
}

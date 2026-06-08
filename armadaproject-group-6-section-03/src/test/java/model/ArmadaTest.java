/**
 * @author Jeliel Brown
 * The test file for Armada.java
 */

package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import armada.model.Armada;
import armada.model.Move;

public class ArmadaTest {

    @Test
    public void testGetMoveCount() {
        // Setup
        Armada armada = new Armada("file:data/armada_00_in.txt");
        // Invoke
        int moveCount = armada.getMoveCount();
        // Analyze
        assertEquals(0, moveCount); // Expected: 0
    }

    @Test
    public void testGetSize() {
        // Setup
        Armada armada = new Armada("file:data/armada_00_in.txt");
        // Invoke
        int size = armada.getSize();
        // Analyze
        assertFalse(size > 0);
    }

    @Test
    public void testMakeMove() {
        // Setup
        Armada armada = new Armada("file:data/armada_00_in.txt");
        Move move = new Move(1, 1);
        // Invoke
        boolean moved = armada.makeMove(move);
        // Analyze
        assertTrue(moved);
    }
    
}

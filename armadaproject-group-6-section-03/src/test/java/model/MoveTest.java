/**
 * @author Jeliel Brown
 * The test file for Move.java
 * As testing is rather redundant for this simple class, these JUnit
 * tests are only for equals(), toString(), and the constructor.
 */

package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

import armada.model.Move;

public class MoveTest {
    
    @Test
    public void testConstructor() {
        // Setup
        Move move = new Move(3, 5);
        // Invoke & Analyze
        assertEquals(3, move.getRow());
        assertEquals(5, move.getCol());
    }

    @Test
    public void testEquals() {
        // Setup
        Move moveOne = new Move(2, 4);
        Move moveTwo = new Move(2, 4);
        Move moveThree = new Move(9, 1);
        // Invoke & Analyze
        assertEquals(moveOne, moveTwo); // expected to be equal
        assertNotEquals(moveOne, moveThree); // expected to be unequal
    }

    @Test
    public void testToString() {
        // Setup
        Move move = new Move(1, 2);
        // Invoke & Analyze
        assertEquals("ROW: 1, COLUMN: 2", move.toString());
    }

}

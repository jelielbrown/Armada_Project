/**
 * @author Jeliel Brown
 * JUnit tests for ArmadaCLI.java
 */

package model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

import armada.view.ArmadaCLI;

public class ArmadaCLITest {
    
    @Test
    public void testNewGameInitialization() {
        // Setup
        ArmadaCLI cli = new ArmadaCLI();
        // Invoke
        cli.newGame("file:data/armada_06_in.txt");
        // Analyze
        cli.displayBoard();
    }

    @Test
    public void testValidMove() {
        // Setup
        ArmadaCLI cli = new ArmadaCLI();
        cli.newGame("file:data/armada_06_in.txt");
        // Invoke
        cli.makeMove(1, 1);
        // Analyze
        assertDoesNotThrow(() -> cli.makeMove(1, 1));
    }

    @Test
    public void testInvalidMoveHandling() {
        // Setup
        ArmadaCLI cli = new ArmadaCLI();
        cli.newGame("file:data/armada_06_in.txt");
        // Invoke
        cli.makeMove(-1, -1);
        // Analyze
        assertDoesNotThrow(() -> cli.makeMove(-1, -1));
    }

}

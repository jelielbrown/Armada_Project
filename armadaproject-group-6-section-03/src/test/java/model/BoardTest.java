/**
 * @author Jeliel Brown
 * JUnit tests for Board.java
 */

package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import armada.model.ArmadaException;
import armada.model.Board;
import armada.model.BoardSymbol;

public class BoardTest {
    
    @Test
    public void testGetSize() throws ArmadaException {
        // Setup
        Board board = new Board("file:data/armada_00_in.txt");
        // Invoke
        int size = board.getSize();
        // Analyze
        assertEquals(3, size); // The board's size should be 3
    }

    @Test
    public void testGetAndSetSymbolAt() throws ArmadaException {
        // Setup
        Board board = new Board("file:data/armada_00_in.txt");
        board.setSymbolAt(BoardSymbol.SHIP, 1, 1);
        // Invoke
        BoardSymbol symbol = board.getSymbolAt(1, 1);
        // Analyze
        assertEquals(BoardSymbol.SHIP, symbol); // The symbol should be a ship at (1, 1)
    }

    @Test
    public void testFullBoard() throws ArmadaException {
        // Setup
        Board board = new Board("file:data/armada_00_in.txt");
        for(int r = 0; r < board.getSize(); r++) {
            for(int c = 0; c < board.getSize(); c++) {
                board.setSymbolAt(BoardSymbol.SHIP, r, c);
            }
        }
        // Invoke
        boolean full = board.boardFull();
        // Analyze
        assertTrue(full); // The board should be full
    }

}

/**
 * @authors Jeliel Brown, Evan Althouse & Alex Teske
 */

 package armada.model;

 import java.io.BufferedReader;
 import java.io.FileReader;
 import java.io.IOException;
 
 public class Board {
 
     private final int size;
     private BoardSymbol[][] board;
     private int[] rowCounts;
     private int[] colCounts;
 
     public Board(String filename) throws ArmadaException {
         try {
             BufferedReader reader = new BufferedReader(new FileReader(filename));
             this.size = Integer.parseInt(reader.readLine());
             this.board = new BoardSymbol[this.size][this.size];
 
             String[] rowTokens = reader.readLine().split(" ");
             String[] colTokens = reader.readLine().split(" ");
             this.rowCounts = new int[rowTokens.length];
             this.colCounts = new int[colTokens.length];
 
             for (int i = 0; i < rowTokens.length; i++) {
                 this.rowCounts[i] = Integer.parseInt(rowTokens[i]);
                 this.colCounts[i] = Integer.parseInt(colTokens[i]);
             }
 
             for (int i = 0; i < this.size; i++) {
                 String line = reader.readLine();
                 for (int j = 0; j < this.size; j++) {
                     if (line.charAt(j) == 'S') {
                         setSymbolAt(BoardSymbol.SHIP, i, j);
                     } else if (line.charAt(j) == '.') {
                         setSymbolAt(BoardSymbol.WATER, i, j);
                     } else {
                         setSymbolAt(BoardSymbol.BLANK, i, j);
                     }
                 }
             }
 
             reader.close();
         } catch (IOException e) {
             throw new ArmadaException("Error reading the board file: " + e.getMessage());
         } catch (NumberFormatException e) {
             throw new ArmadaException("Invalid number format in the file: " + e.getMessage());
         } catch (Exception e) {
             throw new ArmadaException("An unexpected error occurred: " + e.getMessage());
         }
     }
 
     public Board(int size, int[] rowCounts, int[] colCounts) {
         this.size = size;
         this.board = new BoardSymbol[size][size];
         this.rowCounts = rowCounts;
         this.colCounts = colCounts;
     }
 
     public int getSize() {
         return size;
     }
 
     public int getRowCount(int r) {
         return rowCounts[r];
     }
 
     public int[] getRowCounts() {
         return rowCounts;
     }
 
     public int getColCount(int c) {
         return colCounts[c];
     }
 
     public int[] getColCounts() {
         return colCounts;
     }
 
     public BoardSymbol getSymbolAt(int r, int c) {
         return board[r][c];
     }
 
     // Add getCell method to retrieve a cell
     public BoardSymbol getCell(int r, int c) {
         if (r < 0 || r >= size || c < 0 || c >= size) {
             throw new IndexOutOfBoundsException("Invalid cell coordinates.");
         }
         return board[r][c];
     }
 
     public boolean boardFull() {
         for (int r = 0; r < rowCounts.length; r++) {
             for (int c = 0; c < colCounts.length; c++) {
                 if (board[r][c] == BoardSymbol.BLANK) {
                     return false;
                 }
             }
         }
         return true;
     }
 
     public void setSymbolAt(BoardSymbol symbol, int r, int c) {
         if (r < 0 || r >= size || c < 0 || c >= size) {
             throw new IndexOutOfBoundsException("Invalid cell coordinates.");
         }
         board[r][c] = symbol;
     }
 
     @Override
     public String toString() {
         StringBuilder boardString = new StringBuilder();
 
         for (int r = 0; r < rowCounts.length; r++) {
             for (int c = 0; c < colCounts.length; c++) {
                 boardString.append(String.format("%3s", getSymbolAt(r, c).getSymbol()));
             }
             boardString.append(String.format("%3s", getRowCount(r))).append("\n");
         }
 
         for (int i : getColCounts()) {
             boardString.append(String.format("%3s", i));
         }
 
         return boardString.toString();
     }
 }
 
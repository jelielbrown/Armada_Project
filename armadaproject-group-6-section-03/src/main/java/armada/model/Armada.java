/**
 * @authors Jeliel Brown, Evan Althouse & Alex Teske
 */

 package armada.model;
 import java.util.ArrayList;
 import java.util.Collection;
 import java.util.List;
 //import java.util.Set;
 
 import backtracker.Configuration;
 
 public class Armada implements Configuration<Armada> {
 
     private Board board;
     private String filename;
     private int moveCount;
     private int[] currentRowCounts;
     private int[] currentColCounts;
     private List<ArmadaObserver> observers = new ArrayList<>();
     private Armada previous;
 
     public Armada(String filename) throws ArmadaException {
         this.filename = filename;
         this.board = new Board(filename);    
         this.moveCount = 0;
         this.currentRowCounts = new int[board.getSize()];
         this.currentColCounts = new int[board.getSize()];
         for (int i = 0; i < board.getSize(); i++) {
             for (int j = 0; j < board.getSize(); j++) {
                 if (board.getSymbolAt(i, j) == BoardSymbol.SHIP) {
                     currentRowCounts[i] += 1;
                     currentColCounts[j] += 1;
                 }
             }
         }
         updateWater();
     }
 
     // deep copy constructor
     public Armada(Armada original) {
         this.board = new Board(original.getSize(), original.getRowCounts(), original.getColCounts());
         this.filename = original.getFilename();
         this.moveCount = original.getMoveCount();
         this.currentRowCounts = new int[board.getSize()];
         this.currentColCounts = new int[board.getSize()];
         for (int i = 0; i < original.getSize(); i++) {
             for (int j = 0; j < original.getSize(); j++) {
                 try {
                     board.setSymbolAt(original.getSymbolAt(i, j), i, j);
                 } catch (ArmadaException ae) {
                     throw new RuntimeException("Error copying board symbol", ae);
                 }
             }
         }
         for (int i = 0; i < board.getSize(); i++) {
             for (int j = 0; j < board.getSize(); j++) {
                 if (board.getSymbolAt(i, j) == BoardSymbol.SHIP) {
                     currentRowCounts[i] += 1;
                     currentColCounts[j] += 1;
                 }
             }
         }
     }
 
     @Override
     public Collection<Armada> getSuccessors() {
         List<Armada> successors = new ArrayList<>();
         for (Move move : getPossibleMoves()) {
             Armada next = new Armada(this);
             next.makeMove(move);
             next.setPrevious(this);
             successors.add(next);
         }
         return successors;
     }
     
 
     public String getFilename() {
         return filename;
     }
 
     public int getMoveCount() {
         return moveCount;
     }
 
     public int[] getCurrentRowCounts() {
         return currentRowCounts.clone();  
     }
 
     public int[] getCurrentColCounts() {
         return currentColCounts.clone();  
     }
 
     public int getSize() {
         return board.getSize();
     }
 
     public int getCurrentRowCount(int row) {
         return currentRowCounts[row];
     }
 
     public int getCurrentColCount(int col) {
         return currentColCounts[col];
     }
 
     public Armada getPrevious() {
         return previous;
     }
 
     public GameState getGameState() {
         for (int i = 0; i < getRowCounts().length; i++) {
             if (getCurrentRowCount(i) != getRowCounts()[i] || getCurrentColCount(i) != getColCounts()[i]) {
                 return GameState.IN_PROGRESS;
             }
         }
         
         List<Move> possibleMoves = getPossibleMoves();
         if (possibleMoves.isEmpty()) { 
             return GameState.NO_MOVES;
         } else {
             return GameState.WON;
         }
     }
 
     public BoardSymbol getSymbolAt(int row, int col) throws ArmadaException {
         if (row >= getSize() || col >= getSize()) {
             throw new ArmadaException("Invalid coordinates.");
         } else {
             return board.getSymbolAt(row, col);
         }
     }
 
     public int[] getRowCounts() {
         return board.getRowCounts();
     }
 
     public int[] getColCounts() {
         return board.getColCounts();
     }
 
     public List<Move> getPossibleMoves() {
         List<Move> possibleMoves = new ArrayList<>();
         int[] rowCounts = getRowCounts();
         int[] colCounts = getColCounts();
         for (int row = 0; row < getSize(); row++) {
             if (getCurrentRowCount(row) < rowCounts[row]) {
                 for (int col = 0; col < getSize(); col++) {
                     if (getCurrentColCount(col) < colCounts[col]) {
                         try {
                             if (getSymbolAt(row, col) == BoardSymbol.BLANK) {
                                 possibleMoves.add(new Move(row, col));
                             }
                         } catch (ArmadaException ae) {
                             System.err.println(ae.getMessage());
                         }
                     }
                 }
             }
         }
         return possibleMoves;
     }
 
     public List<Move> getSolutionMoves() {
         ArmadaSolver solutionSolver = ArmadaSolver.solve(this);  
         return solutionSolver.getSolutionMoves(); 
     }
 
     public void setPrevious(Armada previous) {
         this.previous = previous;
     }
 
     private void notifyObserver() {
         for (ArmadaObserver observer : observers) {
             observer.boardUpdated();
         }
     }
 
     public void registerObserver(ArmadaObserver observer) {
         observers.add(observer);
     }
 
     public boolean makeMove(Move move) {
         if (getPossibleMoves().contains(move)) {
             board.setSymbolAt(BoardSymbol.SHIP, move.getRow(), move.getCol());
             currentColCounts[move.getCol()] += 1;
             currentRowCounts[move.getRow()] += 1;
             moveCount++;
             updateWater();
             return true;
         } else {
             return false;
         }
     }
 
     public void updateWater() {
         int[] rowCounts = getRowCounts();
         int[] colCounts = getColCounts();
         for (int s = 0; s < getSize(); s++) {
             if (getCurrentRowCount(s) == rowCounts[s]) {
                 for (int i = 0; i < getSize(); i++) {
                     if (board.getSymbolAt(s, i) == BoardSymbol.BLANK) {
                         board.setSymbolAt(BoardSymbol.WATER, s, i);
                     }
                 }
             }
             if (getCurrentColCount(s) == colCounts[s]) {
                 for (int i = 0; i < getSize(); i++) {
                     if (board.getSymbolAt(i, s) == BoardSymbol.BLANK) {
                         board.setSymbolAt(BoardSymbol.WATER, i, s);
                     }
                 }
             }
         }
         notifyObserver();
     }
 
     public void resetGame() {
         try {
             this.board = new Board(filename);
         } catch (ArmadaException ae) {
             throw new RuntimeException("Error resetting game", ae);
         }
         
         this.moveCount = 0;
         this.currentRowCounts = new int[board.getSize()];
         this.currentColCounts = new int[board.getSize()];
         for (int i = 0; i < board.getSize(); i++) {
             for (int j = 0; j < board.getSize(); j++) {
                 if (board.getSymbolAt(i, j) == BoardSymbol.SHIP) {
                     currentRowCounts[i] += 1;
                     currentColCounts[j] += 1;
                 }
             }
         }
     }
 
     @Override
     public boolean isValid() {
         for (int i = 0; i < getSize(); i++) {
             if (getCurrentRowCount(i) > getRowCounts()[i] ||
                 getCurrentColCount(i) > getColCounts()[i]) {
                 return false;
             }
         }
         return true;
     }
 
     @Override
     public boolean isGoal() {
         for (int i = 0; i < getSize(); i++) {
             if (getCurrentRowCount(i) != getRowCounts()[i] ||
                 getCurrentColCount(i) != getColCounts()[i]) {
                 return false;
             }
         }
         return true;
     }
 
     @Override
     public String toString() {
         return "Moves: " + getMoveCount() + "\n" + board.toString();
     }
 
     public static void main(String[] args) throws ArmadaException {
         Armada g1 = new Armada("data/armada_07_in.txt");    
         System.out.println("Initial board:");
         System.out.println(g1);
 
         System.out.println("Possible moves:");
         System.out.println(g1.getPossibleMoves());
     }
 }
 
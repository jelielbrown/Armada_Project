/**
 * @author Alex Teske & Evan Althouse
 */

 package armada.model;

 import java.util.Map;
 import java.util.HashMap;
 
 public enum BoardSymbol {
     BLANK('-'),
     WATER('.'),
     SHIP('S');
 
     public Map<BoardSymbol, BoardSymbol> NEXT;
     private char symbol;
 
     private BoardSymbol(char symbol) {
         this.symbol = symbol;
         this.NEXT = new HashMap<>();
     }
 
     public char getSymbol() {
         return symbol;
     }

     public void addNextSymbol(BoardSymbol from, BoardSymbol to) {
         NEXT.put(from, to);
     }
 
     public BoardSymbol getNext(BoardSymbol from) {
         return NEXT.get(from);
     }
 
     @Override
     public String toString() {
         return String.valueOf(symbol);
     }
 }
 
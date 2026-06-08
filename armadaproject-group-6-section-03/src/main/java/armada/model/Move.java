/**
 * @author Jeliel Brown, Evan Althouse & Alex Teske
 */

 package armada.model;

 public class Move {
     
     private int row;
     private int col;
 
     public Move(int r, int c) {
         this.row = r;
         this.col = c;
     }
 
     public int getRow() {
         return row;
     }
 
     public int getCol() {
         return col;
     }
 
     @Override
     public String toString() {
         return "ROW: " + row + ", COLUMN: " + col;
     }
 
     @Override
     public boolean equals(Object o) {
         Move other = (Move)o;
         if (this.getRow() == other.getRow() && this.getCol() == other.getCol()) {
             return true;
         }
         else {
             return false;
         }
     }
 
 }
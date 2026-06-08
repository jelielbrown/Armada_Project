/**
 * @author Jeliel Brown & Evan Althouse
 */

 package armada.model;

 public enum GameState {
     NEW("The game is starting."),
     IN_PROGRESS("The game is ongoing."),
     NO_MOVES("No moves are left, the game is over."),
     WON("The game has been won.");
 
     private String description;
 
     GameState(String description) {
         this.description = description;
     }
 
     public String getDescription() {
         return description;
     }
 }
 
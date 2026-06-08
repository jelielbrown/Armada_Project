package armada.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import armada.model.Armada;
import armada.model.ArmadaException;
import armada.model.ArmadaSolver;
import armada.model.Board;
import armada.model.Move;
import backtracker.Backtracker;

public class ArmadaCLI {

    private Armada armada;
    private Scanner scanner;
    private Board board;

    public ArmadaCLI() {
        scanner = new Scanner(System.in);
        initializeGame();
    }

    private void initializeGame() {
        System.out.println("Enter the filename for the puzzle: ");
        String filename = scanner.nextLine();
        try {
            armada = new Armada(filename);
            System.out.println("The game has been initialized! Type 'help' to see a list of available commands!");
            run();
        } catch (ArmadaException e) {
            System.err.println("Failed to load puzzle: " + e.getMessage());
        }
    }

    private void printHelp() {
        System.out.println("AVAILABLE COMMANDS");
        System.out.println("----------------");
        System.out.println("help - displays the command list.");
        System.out.println("board - displays the current board.");
        System.out.println("reset - resets the board.");
        System.out.println("new <puzzle_filename> - begins a new puzzle.");
        System.out.println("move <row> <col> - places a ship at the coordinates.");
        System.out.println("hint - provides a valid move for the player.");
        System.out.println("quit - exits the game.");
    }

    public void newGame(String filename) {
        try {
            armada = new Armada(filename);
            System.out.println("A new game has been started with " + filename + "!");
        } catch (ArmadaException e) {
            System.err.println("Failed to start new game: " + e.getMessage());
        }
    }

    public void displayBoard() {
        System.out.println(armada);
    }

    private void displayHint() {
        ArmadaSolver armadaSolver = ArmadaSolver.solve(new Armada(armada));
    
        if (armadaSolver != null && !armadaSolver.getMoves().isEmpty()) {
            Move firstMove = armadaSolver.getMoves().get(0);
            System.out.println("HINT: Try placing a ship at (" + firstMove.getRow() + ", " + firstMove.getCol() + ").");
        } else {
            System.out.println("No valid moves were found.");
        }
    }

    public Board getBoard() {
        return board;
    }

    private void resetBoard() {
        System.out.println("Enter the filename for the puzzle to reset: ");
        String filename = scanner.nextLine();
        try {
            armada = new Armada(filename);
            System.out.println("The board has been reset!");
        } catch (ArmadaException e) {
            System.err.println("Failed to reset board: " + e.getMessage());
        }
    }

    private void quitGame() {
        System.out.println("Quitting the game...");
        scanner.close();
    }

    public void makeMove(int row, int col) {
        if (armada.makeMove(new Move(row, col))) {
            System.out.println("A move has been placed at: (" + row + ", " + col + ").");
        } else {
            System.out.println("Invalid move! Please try again.");
        }
    }

    private void solveGame() {
        Backtracker<Armada> backtracker = new Backtracker<>(false);
        Armada solution = backtracker.solve(armada);

        if (solution == null) {
            System.out.println("No solution was found.");
        } else {
            List<Armada> path = new ArrayList<>();

            while (solution != null) {
                path.add(0, solution);
                solution = solution.getPrevious();
            }

            for (Armada state : path) {
                System.out.println(state);
                try {
                    Thread.sleep(500);  // Avoid using sleep in the main thread if possible
                } catch (InterruptedException IE) {
                    // Do nothing
                }
            }
        }
    }

    private void run() {
        while (true) {
            displayBoard();
            System.out.println("Enter a command: ");
            String input = scanner.nextLine().trim();
            String[] tokens = input.split(" ");

            if (tokens.length == 0) {
                continue;
            }

            String command = tokens[0].toLowerCase();

            switch (command) {
                case "help":
                    printHelp();
                    break;
                case "board":
                    displayBoard();
                    break;
                case "reset":
                    resetBoard();
                    break;
                case "new":
                    if (tokens.length < 2) {
                        System.out.println("Required format: new <puzzle_filename>");
                    } else {
                        newGame(tokens[1]);
                    }
                    break;
                case "move":
                    if (tokens.length < 3) {
                        System.out.println("Required format: move <row> <col>");
                    } else {
                        try {
                            int row = Integer.parseInt(tokens[1]);
                            int col = Integer.parseInt(tokens[2]);
                            makeMove(row, col);
                        } catch (NumberFormatException NFE) {
                            System.out.println("Invalid row or column number!");
                        }
                    }
                    break;
                case "hint":
                    displayHint();
                    break;
                case "quit":
                    quitGame();
                    return;
                default:
                    System.out.println("Unknown command! Type 'help' for a list of valid commands.");
                    break;
            }
        }
    }

    public static void main(String[] args) {
        new ArmadaCLI();
    }
}

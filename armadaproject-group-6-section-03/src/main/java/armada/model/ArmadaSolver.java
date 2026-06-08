/**
 * @author Jeliel Brown, Evan Althouse & Alex Teske
 */

package armada.model;

import backtracker.Backtracker;
import backtracker.Configuration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ArmadaSolver implements Configuration<ArmadaSolver> {
    
    private Armada armada;
    private Set<String> seen;
    private List<Move> moves;
    public static int configCount = 0;

    public ArmadaSolver(Armada armada) {
        this.armada = armada;
        this.seen = new HashSet<>();
        this.moves = new ArrayList<>();
    }

    public ArmadaSolver(Armada armada, Set<String> seen, List<Move> moves) {
        this.armada = armada;
        this.seen = seen;
        this.moves = moves;
    }

    public Armada getArmada() {
        return armada;
    }

    public Set<String> getSeen() {
        return seen;
    }

    public List<Move> getMoves() {
        return moves;
    }

    public void addMove(Move move) {
        moves.add(move);
    }

    public Collection<ArmadaSolver> getSuccessors() {
        Collection<ArmadaSolver> successors = new ArrayList<>();
        for (Move m : getArmada().getPossibleMoves()) {
            Armada futureArmada = new Armada(getArmada());
            if (futureArmada.makeMove(m)) {
                ArmadaSolver futureSolver = new ArmadaSolver(futureArmada, getSeen(), new ArrayList<Move>(getMoves()));
                futureSolver.addMove(m);
                successors.add(futureSolver);
            }
        }
        return successors;
    }

    public boolean isValid() {
        return (!armada.getGameState().equals(GameState.NO_MOVES));
    }

    public boolean isGoal() {
        return (armada.getGameState().equals(GameState.WON));
    }

    public List<Move> getSolutionMoves() {
        return this.moves;
    }

    public static ArmadaSolver solve(Armada armada) {
        ArmadaSolver start = new ArmadaSolver(armada);
        Backtracker<ArmadaSolver> bt = new Backtracker<>(false);
        return bt.solve(start);
    }

    @Override
    public String toString() {
        StringBuilder st = new StringBuilder();
        for (Move m : moves) {
            st.append(m).append("\n");
        }
        st.append(armada.toString());
        return st.toString();
    }
    
    //testing
    // public static void main(String[] args) {
    //     Armada game = new Armada("data/armada_04_in.txt");
    //     System.out.println(solve(game));
    // }

}

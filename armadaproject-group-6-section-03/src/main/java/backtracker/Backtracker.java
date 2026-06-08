package backtracker;

import java.util.*;

/**
 * This class represents the classic recursive backtracking algorithm.
 * It has a solver that can take a valid configuration and return a
 * solution, if one exists.
 * 
 * @param <C> Configuration type
 */
public class Backtracker<C extends Configuration<C>> {
    private boolean debug;
    private int totalConfigs;
    private Set<C> solutions;

    /**
     * Initialize a new backtracker
     * 
     * @param debug Is debugging output enabled?
     */
    public Backtracker(boolean debug) {
        this.debug = debug;
        if (this.debug) {
            System.out.println("backtracker.Backtracker debugging enabled...");
        }
        this.totalConfigs = 0;
        this.solutions = new HashSet<>();
    }

    public int getTotalConfigs() {
        return totalConfigs;
    }

    public int getSolutionCount() {
        return solutions.size();
    }

    public Set<C> getSolutions() {
        return solutions;
    }

    /**
     * A utility routine for printing out various debug messages.
     * 
     * @param msg The type of config being looked at (current, goal, 
     *            successor, e.g.)
     * @param config The config to display
     */
    private void logDebugInfo(String msg, C config) {
        if (this.debug) {
            System.out.println(msg + ":\n" + config);
        }
    }

    /**
     * Try to find a solution, if one exists, for a given configuration.
     * 
     * @param config A valid configuration
     * @return A solution config, or null if no solution
     */
    public C solve(C config) {
        logDebugInfo("Current config", config);
        if (config.isGoal()) {
            logDebugInfo("\tGoal config", config);
            return config;
        } else {
            for (C child : config.getSuccessors()) {
                if (child.isValid()) {
                    logDebugInfo("\tValid successor", child);
                    this.totalConfigs++;
                    C sol = solve(child);
                    if (sol != null) {
                        return sol;
                    }
                } else {
                    logDebugInfo("\tInvalid successor", child);
                }
            }
        }
        return null;
    }

    /**
     * Try to find ALL solutions, if one exists, for a given configuration.
     * 
     * @param config A valid configuration
     */
    public void solveAll(C config) {
        logDebugInfo("Current config", config);
        if (config.isGoal()) {
            logDebugInfo("\tGoal config", config);
            this.solutions.add(config);
            System.out.print(".");
        } else {
            for (C child : config.getSuccessors()) {
                if (child.isValid()) {
                    logDebugInfo("\tValid successor", child);
                    this.totalConfigs++;
                    solveAll(child); // Recursively find all solutions
                } else {
                    logDebugInfo("\tInvalid successor", child);
                }
            }
        }
    }
}

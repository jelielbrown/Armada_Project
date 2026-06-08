/**
 * @author Jeliel Brown
 */

package armada.model;

public interface ArmadaObserver {
    
    void updateBoard(int fromRow, int fromCol, int toRow, int toCol);
    void boardUpdated();

}

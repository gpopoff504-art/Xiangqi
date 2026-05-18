/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

/**
 * El Canon. Se mueve como el Carro pero para capturar
 * necesita exactamente 1 pieza intermedia (pantalla).
 * @author gpopo
 */
public class Canon extends Piece {

    public Canon(boolean isRed, int row, int col) {
        super(isRed, row, col);
    }

    @Override
    public String getName() { return "Canon"; }

    @Override
    protected String getSpriteFileName() { return "Cannon"; }

    @Override
    public boolean isValidMove(int toRow, int toCol, Piece[][] board) {
        try {
            if (toRow == row && toCol == col) return false;

            // Solo movimiento en linea recta
            if (toRow != row && toCol != col) return false;

            int between = countPiecesBetween(toRow, toCol, board);

            if (board[toRow][toCol] == null) {
                // Movimiento sin captura: camino libre
                return between == 0;
            } else {
                // Captura: debe haber exactamente 1 pieza intermedia
                if (board[toRow][toCol].isRed() == this.isRed) return false;
                return between == 1;
            }
        } catch (Exception e) {
            System.out.println("Error validando movimiento Canon: " + e.getMessage());
            return false;
        }
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

/**
 * El Caballo. Se mueve 1 paso ortogonal + 1 diagonal.
 * Bloqueado si la primera casilla esta ocupada.
 * @author gpopo
 */
public class Caballo extends Piece {

    public Caballo(boolean isRed, int row, int col) {
        super(isRed, row, col);
    }

    @Override
    public String getName() { return "Caballo"; }

    @Override
    protected String getSpriteFileName() { return "Horse"; }

    @Override
    public boolean isValidMove(int toRow, int toCol, Piece[][] board) {
        try {
            if (isSameColor(toRow, toCol, board)) return false;

            int dr = toRow - row;
            int dc = toCol - col;

            // Patron de movimiento del caballo: (1,2) o (2,1)
            if (Math.abs(dr) == 2 && Math.abs(dc) == 1) {
                // Mueve 2 vertical primero - verificar casilla de bloqueo
                int blockRow = row + dr / 2;
                if (board[blockRow][col] != null) return false;
            } else if (Math.abs(dr) == 1 && Math.abs(dc) == 2) {
                // Mueve 2 horizontal primero - verificar casilla de bloqueo
                int blockCol = col + dc / 2;
                if (board[row][blockCol] != null) return false;
            } else {
                return false;
            }

            return true;
        } catch (Exception e) {
            System.out.println("Error validando movimiento Caballo: " + e.getMessage());
            return false;
        }
    }
}

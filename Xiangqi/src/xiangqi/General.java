/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

/**
 * El General (Rey). Solo se mueve 1 casilla ortogonal dentro del palacio.
 * Regla especial: dos generales no pueden verse directamente.
 * @author gpopo
 */
public class General extends Piece {

    public General(boolean isRed, int row, int col) {
        super(isRed, row, col);
    }

    @Override
    public String getName() { return "General"; }

    @Override
    protected String getSpriteFileName() { return "King"; }

    @Override
    public boolean isValidMove(int toRow, int toCol, Piece[][] board) {
        try {
            if (isSameColor(toRow, toCol, board)) return false;

            // Solo 1 paso ortogonal
            int dr = Math.abs(toRow - row);
            int dc = Math.abs(toCol - col);
            if (!((dr == 1 && dc == 0) || (dr == 0 && dc == 1))) return false;

            // Debe mantenerse en el palacio
            if (!isInPalace(toRow, toCol)) return false;

            return true;
        } catch (Exception e) {
            System.out.println("Error validando movimiento General: " + e.getMessage());
            return false;
        }
    }

    private boolean isInPalace(int r, int c) {
        if (c < 3 || c > 5) return false;
        if (isRed)  return r >= 7 && r <= 9;
        else        return r >= 0 && r <= 2;
    }
}

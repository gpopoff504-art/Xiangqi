/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

/**
 * El Oficial (Asesor). Se mueve 1 casilla en diagonal, solo dentro del palacio.
 * @author gpopo
 */
public class Oficial extends Piece {

    public Oficial(boolean isRed, int row, int col) {
        super(isRed, row, col);
    }

    @Override
    public String getName() { return "Oficial"; }

    @Override
    protected String getSpriteFileName() { return "Advisor"; }

    @Override
    public boolean isValidMove(int toRow, int toCol, Piece[][] board) {
        try {
            if (isSameColor(toRow, toCol, board)) return false;

            // Solo 1 paso diagonal
            int dr = Math.abs(toRow - row);
            int dc = Math.abs(toCol - col);
            if (dr != 1 || dc != 1) return false;

            // Debe mantenerse en el palacio
            if (!isInPalace(toRow, toCol)) return false;

            return true;
        } catch (Exception e) {
            System.out.println("Error validando movimiento Oficial: " + e.getMessage());
            return false;
        }
    }

    private boolean isInPalace(int r, int c) {
        if (c < 3 || c > 5) return false;
        if (isRed)  return r >= 7 && r <= 9;
        else        return r >= 0 && r <= 2;
    }
}

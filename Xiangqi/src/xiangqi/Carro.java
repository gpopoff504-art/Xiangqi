/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

/**
 * El Carro (Torre). Se mueve horizontal o vertical sin limite.
 * No puede saltar piezas.
 * @author gpopo
 */
public class Carro extends Piece {

    public Carro(boolean isRed, int row, int col) {
        super(isRed, row, col);
    }

    @Override
    public String getName() { return "Carro"; }

    @Override
    protected String getSpriteFileName() { return "Rook"; }

    @Override
    public boolean isValidMove(int toRow, int toCol, Piece[][] board) {
        try {
            if (isSameColor(toRow, toCol, board)) return false;

            // Solo movimiento en linea recta
            if (toRow != row && toCol != col) return false;

            // Camino debe estar libre
            if (!isPathClear(toRow, toCol, board)) return false;

            return true;
        } catch (Exception e) {
            System.out.println("Error validando movimiento Carro: " + e.getMessage());
            return false;
        }
    }
}

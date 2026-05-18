/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

/**
 * El Elefante. Se mueve exactamente 2 casillas en diagonal.
 * No puede cruzar el río:
 *   - Rojo vive en rows 5-9 (su mitad del tablero)
 *   - Negro vive en rows 0-4 (su mitad del tablero)
 * Bloqueado si hay pieza en el punto medio ("ojo del elefante").
 * @author gpopo
 */
public class Elefante extends Piece {

    public Elefante(boolean isRed, int row, int col) {
        super(isRed, row, col);
    }

    @Override public String getName()               { return "Elefante"; }
    @Override protected String getSpriteFileName()  { return "Elephant"; }

    @Override
    public boolean isValidMove(int toRow, int toCol, Piece[][] board) {
        try {
            if (isSameColor(toRow, toCol, board)) return false;

            int dr = toRow - row;
            int dc = toCol - col;

            // Exactamente 2 en diagonal
            if (Math.abs(dr) != 2 || Math.abs(dc) != 2) return false;

            // No puede cruzar el río
            if (isRed  && toRow < 5) return false;   // rojo: solo rows 5-9
            if (!isRed && toRow > 4) return false;   // negro: solo rows 0-4

            // Ojo del elefante libre
            int midRow = row + dr / 2;
            int midCol = col + dc / 2;
            if (board[midRow][midCol] != null) return false;

            return true;
        } catch (Exception e) {
            System.out.println("Error Elefante: " + e.getMessage());
            return false;
        }
    }
}
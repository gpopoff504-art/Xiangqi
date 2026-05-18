/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

/**
 * El Soldado (Peón).
 *
 * Antes de cruzar el río: solo avanza 1 casilla hacia adelante.
 * Después de cruzar el río: puede avanzar 1 o moverse 1 lateral. Nunca retrocede.
 *@author gpopo
 * El río divide el tablero entre rows 4 y 5.
 * Rojo avanza hacia row 0. Cruzó el río cuando row <= 4.
 * Negro avanza hacia row 9. Cruzó el río cuando row >= 5.
 */
public final class Soldado extends Piece {

    public Soldado(boolean isRed, int row, int col) {
        super(isRed, row, col);
    }

    @Override public final String getName()               { return "Soldado"; }
    @Override protected final String getSpriteFileName()  { return "Pawn"; }

    @Override
    public final boolean isValidMove(int toRow, int toCol, Piece[][] board) {
        try {
            if (isSameColor(toRow, toCol, board)) return false;

            int dr = toRow - row;
            int dc = toCol - col;

            if (isRed) {
                // Rojo avanza hacia filas menores (row 0)
                boolean cruzado = (row <= 4);
                if (!cruzado) {
                    return dr == -1 && dc == 0;
                } else {
                    if (dr == -1 && dc == 0)          return true;  // adelante
                    if (dr == 0 && Math.abs(dc) == 1) return true;  // lateral
                    return false;
                }
            } else {
                // Negro avanza hacia filas mayores (row 9)
                boolean cruzado = (row >= 5);
                if (!cruzado) {
                    return dr == 1 && dc == 0;
                } else {
                    if (dr == 1 && dc == 0)           return true;
                    if (dr == 0 && Math.abs(dc) == 1) return true;
                    return false;
                }
            }
        } catch (Exception e) {
            System.out.println("Error Soldado: " + e.getMessage());
            return false;
        }
    }
}


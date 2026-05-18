/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

import java.awt.Image;
import javax.swing.ImageIcon;

/**
 * Clase abstracta base para todas las piezas del juego.
 * @author gpopo
 */
public abstract class Piece {

    protected boolean isRed;
    protected int row;
    protected int col;
    protected Image sprite;

    public Piece(boolean isRed, int row, int col) {
        this.isRed = isRed;
        this.row   = row;
        this.col   = col;
        loadSprite();
    }

    // Metodo abstracto - cada pieza define sus movimientos validos
    public abstract boolean isValidMove(int toRow, int toCol, Piece[][] board);

    // Metodo abstracto - nombre de la pieza
    public abstract String getName();

    // Carga el sprite correspondiente
    private void loadSprite() {
        try {
            String color  = isRed ? "Red" : "Black";
            String name   = getSpriteFileName();
            String path   = "/images/English-" + name + "-" + color + ".png";
            java.net.URL url = getClass().getResource(path);
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                sprite = icon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            }
        } catch (Exception e) {
            System.out.println("No se pudo cargar sprite para: " + getName() + " - " + e.getMessage());
        }
    }

    // Nombre del archivo sprite (sin color ni extension)
    protected abstract String getSpriteFileName();

    // Getters y setters
    public boolean isRed()    { return isRed; }
    public int getRow()       { return row; }
    public int getCol()       { return col; }
    public Image getSprite()  { return sprite; }
    public void setRow(int r) { this.row = r; }
    public void setCol(int c) { this.col = c; }

    // Verifica si una celda destino tiene pieza del mismo color
    protected boolean isSameColor(int toRow, int toCol, Piece[][] board) {
        if (board[toRow][toCol] == null) return false;
        return board[toRow][toCol].isRed() == this.isRed;
    }

    // Verifica si el camino horizontal/vertical esta libre (para Carro)
    protected boolean isPathClear(int toRow, int toCol, Piece[][] board) {
        if (row == toRow) {
            int minCol = Math.min(col, toCol) + 1;
            int maxCol = Math.max(col, toCol);
            for (int c = minCol; c < maxCol; c++) {
                if (board[row][c] != null) return false;
            }
        } else if (col == toCol) {
            int minRow = Math.min(row, toRow) + 1;
            int maxRow = Math.max(row, toRow);
            for (int r = minRow; r < maxRow; r++) {
                if (board[r][col] != null) return false;
            }
        }
        return true;
    }

    // Cuenta piezas entre dos puntos en linea recta (para Canon)
    protected int countPiecesBetween(int toRow, int toCol, Piece[][] board) {
        int count = 0;
        if (row == toRow) {
            int minCol = Math.min(col, toCol) + 1;
            int maxCol = Math.max(col, toCol);
            for (int c = minCol; c < maxCol; c++) {
                if (board[row][c] != null) count++;
            }
        } else if (col == toCol) {
            int minRow = Math.min(row, toRow) + 1;
            int maxRow = Math.max(row, toRow);
            for (int r = minRow; r < maxRow; r++) {
                if (board[r][col] != null) count++;
            }
        }
        return count;
    }
}

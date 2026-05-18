/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package xiangqi;

import javax.swing.SwingUtilities;

/**
 *
 * @author gpopo
 */
public class Xiangqi {
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Storage storage = new Storage();
            new App(storage);
        });
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package xiangqi;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
 * @author gpopo
 * Panel del juego.
 * El río NO es una fila jugable — es una franja visual azul
 * pintada sobre el borde entre row 4 y row 5.
 * Las piezas se mueven directamente de row 4 a row 5.
 */
public class GamePanel extends JPanel {

    private IStorage  storage;
    private Player    player1;
    private Player    player2;
    private App       app;
    private JLabel    statusLabel;
    private SidePanel sidePanel;

    private static final Color C_CLARO  = new Color(240, 210, 170);
    private static final Color C_OSCURO = new Color(160,  50,  50);
    private static final Color C_RIO    = new Color( 70, 130, 200);
    private static final Color C_SEL    = new Color( 50, 200,  50, 140);
    private static final Color C_VALID  = new Color( 80, 200,  80, 160);
    private static final Color C_ROJO   = new Color(170,  35,  35);
    private static final Color C_WARN   = new Color(180, 100,   0);

    private static final int CELL = 62;
    private static final int COLS = 9;
    private static final int ROWS = 10;

    private Piece[][] board   = new Piece[ROWS][COLS];
    private int selRow = -1, selCol = -1;
    private boolean turnoRojo = true;

    // ── Capturas ─────────────────────────────────

    private static class CapturaEntry {
        String nombre;
        int    cantidad;
        Image  sprite;
        CapturaEntry(String nombre, Image sprite) {
            this.nombre   = nombre;
            this.cantidad = 1;
            this.sprite   = sprite;
        }
    }

    private ArrayList<CapturaEntry> capPoRojo  = new ArrayList<>();
    private ArrayList<CapturaEntry> capPoNegro = new ArrayList<>();

    // ─────────────────────────────────────────────

    public GamePanel(IStorage storage, Player p1, Player p2, App app) {
        this.storage = storage;
        this.player1 = p1;
        this.player2 = p2;
        this.app     = app;
        initPieces();
        buildUI();
    }

    // ══════════════════════════════════════════════
    // UI
    // ══════════════════════════════════════════════

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 240, 240));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_ROJO);
        header.setBorder(new EmptyBorder(10, 15, 10, 15));

        JPanel info = new JPanel(new GridLayout(1, 2));
        info.setOpaque(false);
        JLabel lNegro = new JLabel("NEGRO: " + player2.getUsername(), SwingConstants.LEFT);
        lNegro.setFont(new Font("SansSerif", Font.BOLD, 12));
        lNegro.setForeground(new Color(255, 210, 210));
        JLabel lRojo = new JLabel("ROJO: " + player1.getUsername(), SwingConstants.RIGHT);
        lRojo.setFont(new Font("SansSerif", Font.BOLD, 12));
        lRojo.setForeground(Color.WHITE);
        info.add(lNegro);
        info.add(lRojo);

        JButton btnRetiro = new JButton("Retirarse");
        btnRetiro.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnRetiro.setBackground(new Color(200, 50, 50));
        btnRetiro.setForeground(Color.WHITE);
        btnRetiro.setFocusPainted(false);
        btnRetiro.setBorder(new EmptyBorder(5, 12, 5, 12));
        btnRetiro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRetiro.addActionListener(e -> confirmarRetiro());

        header.add(info,      BorderLayout.CENTER);
        header.add(btnRetiro, BorderLayout.EAST);

        // Centro: tablero + panel lateral
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(new Color(240, 240, 240));
        sidePanel = new SidePanel();
        centro.add(new BoardPanel(), BorderLayout.CENTER);
        centro.add(sidePanel,        BorderLayout.EAST);

        // Barra de estado
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusBar.setBackground(new Color(225, 225, 225));
        statusBar.setBorder(new EmptyBorder(6, 10, 6, 10));
        statusLabel = new JLabel("Turno: ROJO  (" + player1.getUsername() + ")");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusLabel.setForeground(C_ROJO);
        statusBar.add(statusLabel);

        add(header,    BorderLayout.NORTH);
        add(centro,    BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }

    // ══════════════════════════════════════════════
    // PIEZAS INICIALES
    // ══════════════════════════════════════════════

    private void initPieces() {
        // Negro (filas 0-3)
        board[0][0] = new Carro(false,    0, 0);
        board[0][1] = new Caballo(false,  0, 1);
        board[0][2] = new Elefante(false, 0, 2);
        board[0][3] = new Oficial(false,  0, 3);
        board[0][4] = new General(false,  0, 4);
        board[0][5] = new Oficial(false,  0, 5);
        board[0][6] = new Elefante(false, 0, 6);
        board[0][7] = new Caballo(false,  0, 7);
        board[0][8] = new Carro(false,    0, 8);
        board[2][1] = new Canon(false,    2, 1);
        board[2][7] = new Canon(false,    2, 7);
        for (int c : new int[]{0, 2, 4, 6, 8})
            board[3][c] = new Soldado(false, 3, c);

        // Rojo (filas 6-9)
        board[9][0] = new Carro(true,    9, 0);
        board[9][1] = new Caballo(true,  9, 1);
        board[9][2] = new Elefante(true, 9, 2);
        board[9][3] = new Oficial(true,  9, 3);
        board[9][4] = new General(true,  9, 4);
        board[9][5] = new Oficial(true,  9, 5);
        board[9][6] = new Elefante(true, 9, 6);
        board[9][7] = new Caballo(true,  9, 7);
        board[9][8] = new Carro(true,    9, 8);
        board[7][1] = new Canon(true,    7, 1);
        board[7][7] = new Canon(true,    7, 7);
        for (int c : new int[]{0, 2, 4, 6, 8})
            board[6][c] = new Soldado(true, 6, c);
    }

    // ══════════════════════════════════════════════
    // LÓGICA DE CLICK
    // ══════════════════════════════════════════════

    private void handleClick(int row, int col) {
        try {
            if (selRow == -1) {
                // Seleccionar pieza propia
                if (board[row][col] != null) {
                    boolean esRoja = board[row][col].isRed();
                    if ((turnoRojo && esRoja) || (!turnoRojo && !esRoja)) {
                        selRow = row;
                        selCol = col;
                    }
                }
            } else {
                // Ya hay pieza seleccionada
                if (board[row][col] != null) {
                    boolean esRoja = board[row][col].isRed();
                    // Clic en pieza propia → cambiar selección
                    if ((turnoRojo && esRoja) || (!turnoRojo && !esRoja)) {
                        selRow = row;
                        selCol = col;
                        repaint();
                        return;
                    }
                }

                Piece pieza = board[selRow][selCol];

                if (pieza != null && pieza.isValidMove(row, col, board)) {
                    // Movimiento válido
                    boolean capturoGeneral = (board[row][col] instanceof General);
                    boolean rojoCapturado  = capturoGeneral && !turnoRojo;

                    if (board[row][col] != null)
                        registrarCaptura(board[row][col], turnoRojo);

                    board[row][col]       = pieza;
                    board[selRow][selCol] = null;
                    pieza.setRow(row);
                    pieza.setCol(col);
                    selRow    = -1;
                    selCol    = -1;
                    turnoRojo = !turnoRojo;

                    String nombre = turnoRojo ? player1.getUsername() : player2.getUsername();
                    statusLabel.setText("Turno: " + (turnoRojo ? "ROJO" : "NEGRO") + "  (" + nombre + ")");
                    statusLabel.setForeground(turnoRojo ? C_ROJO : new Color(30, 30, 30));
                    sidePanel.repaint();

                    if (capturoGeneral) finalizarJuego(rojoCapturado);

                } else {
                    // Movimiento inválido: detectar si fue por regla de generales
                    if (pieza instanceof General
                            && esMovimientoOrtogonalSimple(selRow, selCol, row, col)
                            && estaEnPalacioGeneral(row, col, pieza.isRed())) {
                        mostrarWarning("¡Movimiento ilegal! Los generales no pueden verse directamente.");
                    }
                    selRow = -1;
                    selCol = -1;
                }
            }
            repaint();
        } catch (Exception e) {
            System.out.println("Error click: " + e.getMessage());
            selRow = -1;
            selCol = -1;
            repaint();
        }
    }

    // ══════════════════════════════════════════════
    // HELPERS DE VALIDACIÓN
    // ══════════════════════════════════════════════

    /**
     * Muestra un aviso temporal en la barra de estado (2 segundos)
     * sin interrumpir el flujo con un JOptionPane.
     */
    private void mostrarWarning(String mensaje) {
        statusLabel.setText("⚠  " + mensaje);
        statusLabel.setForeground(C_WARN);
        javax.swing.Timer timer = new javax.swing.Timer(2000, e -> {
            String nombre = turnoRojo ? player1.getUsername() : player2.getUsername();
            statusLabel.setText("Turno: " + (turnoRojo ? "ROJO" : "NEGRO") + "  (" + nombre + ")");
            statusLabel.setForeground(turnoRojo ? C_ROJO : new Color(30, 30, 30));
        });
        timer.setRepeats(false);
        timer.start();
    }

    /** Verifica que el destino es exactamente 1 paso ortogonal desde el origen. */
    private boolean esMovimientoOrtogonalSimple(int fromRow, int fromCol, int toRow, int toCol) {
        int dr = Math.abs(toRow - fromRow);
        int dc = Math.abs(toCol - fromCol);
        return (dr == 1 && dc == 0) || (dr == 0 && dc == 1);
    }

    /** Verifica que (r, c) está dentro del palacio del color indicado. */
    private boolean estaEnPalacioGeneral(int r, int c, boolean red) {
        if (c < 3 || c > 5) return false;
        return red ? (r >= 7 && r <= 9) : (r >= 0 && r <= 2);
    }

    // ══════════════════════════════════════════════
    // CAPTURAS
    // ══════════════════════════════════════════════

    private void registrarCaptura(Piece pieza, boolean rojoCaptura) {
        ArrayList<CapturaEntry> lista = rojoCaptura ? capPoRojo : capPoNegro;
        String nombre = pieza.getName();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).nombre.equals(nombre)) {
                lista.get(i).cantidad++;
                return;
            }
        }
        lista.add(new CapturaEntry(nombre, pieza.getSprite()));
    }

    // ══════════════════════════════════════════════
    // FIN DE JUEGO
    // ══════════════════════════════════════════════

    private void confirmarRetiro() {
        String nombreRetira = turnoRojo ? player1.getUsername() : player2.getUsername();
        String nombreGana   = turnoRojo ? player2.getUsername() : player1.getUsername();
        Player ganador      = turnoRojo ? player2 : player1;
        int r = JOptionPane.showConfirmDialog(app,
            nombreRetira + " desea retirarse. ¿Confirmar?",
            "Retiro", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            ganador.addPoints(3);
            storage.updatePlayer(ganador);
            String log = nombreRetira + " se retiró. " + nombreGana + " gana 3 puntos.";
            storage.saveGameLog(log);
            JOptionPane.showMessageDialog(app, log);
            app.irAMenuPrincipal(turnoRojo ? player1 : player2);
        }
    }

    private void finalizarJuego(boolean rojoFueCapturado) {
        Player ganador  = rojoFueCapturado ? player2 : player1;
        Player perdedor = rojoFueCapturado ? player1 : player2;
        ganador.addPoints(3);
        storage.updatePlayer(ganador);
        String log = ganador.getUsername() + " venció a " + perdedor.getUsername() + ". +3 puntos.";
        storage.saveGameLog(log);
        JOptionPane.showMessageDialog(app, log);
        app.irAMenuPrincipal(rojoFueCapturado ? player2 : player1);
    }

    // ══════════════════════════════════════════════
    // TABLERO
    // ══════════════════════════════════════════════

    class BoardPanel extends JPanel {

        public BoardPanel() {
            setPreferredSize(new Dimension(CELL * COLS, CELL * ROWS));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int col = e.getX() / CELL;
                    int row = e.getY() / CELL;
                    if (col >= 0 && col < COLS && row >= 0 && row < ROWS)
                        handleClick(row, col);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,     RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            dibujarCeldas(g2);
            dibujarRio(g2);
            dibujarPalacios(g2);
            dibujarGrid(g2);
            dibujarSeleccion(g2);
            dibujarPiezas(g2);
        }

        private void dibujarCeldas(Graphics2D g2) {
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    g2.setColor(((r + c) % 2 == 0) ? C_CLARO : C_OSCURO);
                    g2.fillRect(c * CELL, r * CELL, CELL, CELL);
                }
            }
        }

        private void dibujarRio(Graphics2D g2) {
            final int RIO_H = 16;
            int y = 5 * CELL - RIO_H / 2;
            g2.setColor(C_RIO);
            g2.fillRect(0, y, COLS * CELL, RIO_H);
            g2.setColor(new Color(35, 80, 155));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(0, y,         COLS * CELL, y);
            g2.drawLine(0, y + RIO_H, COLS * CELL, y + RIO_H);
        }

        private void dibujarPalacios(Graphics2D g2) {
            g2.setColor(new Color(255, 220, 100, 55));
            g2.fillRect(3 * CELL, 0,        3 * CELL, 3 * CELL);
            g2.fillRect(3 * CELL, 7 * CELL, 3 * CELL, 3 * CELL);

            g2.setColor(new Color(160, 130, 40, 170));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(3 * CELL,        0, 6 * CELL,  3 * CELL);
            g2.drawLine(6 * CELL,        0, 3 * CELL,  3 * CELL);
            g2.drawLine(3 * CELL, 7 * CELL, 6 * CELL, 10 * CELL);
            g2.drawLine(6 * CELL, 7 * CELL, 3 * CELL, 10 * CELL);
        }

        private void dibujarGrid(Graphics2D g2) {
            g2.setColor(new Color(0, 0, 0, 25));
            g2.setStroke(new BasicStroke(0.5f));
            for (int r = 0; r <= ROWS; r++)
                g2.drawLine(0, r * CELL, COLS * CELL, r * CELL);
            for (int c = 0; c <= COLS; c++)
                g2.drawLine(c * CELL, 0, c * CELL, ROWS * CELL);
        }

        private void dibujarSeleccion(Graphics2D g2) {
            if (selRow < 0) return;
            g2.setColor(C_SEL);
            g2.fillRect(selCol * CELL, selRow * CELL, CELL, CELL);

            Piece p = board[selRow][selCol];
            if (p == null) return;

            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (!p.isValidMove(r, c, board)) continue;
                    int cx = c * CELL + CELL / 2;
                    int cy = r * CELL + CELL / 2;
                    if (board[r][c] != null) {
                        g2.setColor(new Color(220, 60, 60, 180));
                        g2.setStroke(new BasicStroke(3f));
                        g2.drawOval(c * CELL + 4, r * CELL + 4, CELL - 8, CELL - 8);
                    } else {
                        g2.setColor(C_VALID);
                        g2.fillOval(cx - 10, cy - 10, 20, 20);
                    }
                }
            }
        }

        private void dibujarPiezas(Graphics2D g2) {
            int margin = 4;
            int sz     = CELL - margin * 2;
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (board[r][c] == null) continue;
                    Piece pieza = board[r][c];
                    int x = c * CELL + margin;
                    int y = r * CELL + margin;
                    if (pieza.getSprite() != null) {
                        g2.drawImage(pieza.getSprite(), x, y, sz, sz, null);
                    } else {
                        int cx  = c * CELL + CELL / 2;
                        int cy  = r * CELL + CELL / 2;
                        int rad = sz / 2;
                        g2.setColor(pieza.isRed() ? new Color(200, 30, 30) : new Color(20, 20, 20));
                        g2.fillOval(cx - rad, cy - rad, rad * 2, rad * 2);
                        g2.setColor(Color.WHITE);
                        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                        String lbl = pieza.getName().substring(0, 3).toUpperCase();
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString(lbl, cx - fm.stringWidth(lbl) / 2, cy + fm.getAscent() / 2 - 1);
                    }
                }
            }
        }
    }

    // ══════════════════════════════════════════════
    // PANEL LATERAL DE CAPTURAS
    // ══════════════════════════════════════════════

    class SidePanel extends JPanel {

        private static final int W       = 130;
        private static final int ICON_SZ = 30;

        public SidePanel() {
            setPreferredSize(new Dimension(W, 0));
            setBackground(new Color(220, 220, 220));
            setBorder(new EmptyBorder(10, 6, 10, 6));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int y = 12;
            y = dibujarSeccion(g2, y, "Capturas NEGRO", new Color(40, 40, 40), capPoNegro, true);
            g2.setColor(new Color(180, 180, 180));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(8, y + 8, W - 8, y + 8);
            y += 22;
            dibujarSeccion(g2, y, "Capturas ROJO", C_ROJO, capPoRojo, false);
        }

        private int dibujarSeccion(Graphics2D g2, int yStart, String titulo,
                                   Color tColor, ArrayList<CapturaEntry> capturas,
                                   boolean piezasEranRojas) {
            int x = 8, y = yStart;
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(tColor);
            g2.drawString(titulo, x, y + g2.getFontMetrics().getAscent());
            y += g2.getFontMetrics().getHeight() + 8;

            if (capturas.isEmpty()) {
                g2.setFont(new Font("SansSerif", Font.ITALIC, 10));
                g2.setColor(new Color(130, 130, 130));
                g2.drawString("Ninguna", x + 4, y + g2.getFontMetrics().getAscent());
                y += g2.getFontMetrics().getHeight() + 4;
                return y;
            }

            for (int i = 0; i < capturas.size(); i++) {
                CapturaEntry entry = capturas.get(i);
                if (entry.sprite != null) {
                    g2.drawImage(entry.sprite, x, y, ICON_SZ, ICON_SZ, null);
                } else {
                    g2.setColor(piezasEranRojas ? new Color(200, 30, 30) : new Color(30, 30, 30));
                    g2.fillOval(x, y, ICON_SZ, ICON_SZ);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 8));
                    String lbl = entry.nombre.substring(0, Math.min(3, entry.nombre.length())).toUpperCase();
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(lbl,
                        x + (ICON_SZ - fm.stringWidth(lbl)) / 2,
                        y + (ICON_SZ + fm.getAscent()) / 2 - 2);
                }
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.setColor(new Color(50, 50, 50));
                g2.drawString("x" + entry.cantidad,
                    x + ICON_SZ + 6,
                    y + ICON_SZ / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                y += ICON_SZ + 6;
                if (y + ICON_SZ > getHeight() / 2 - 10) break;
            }
            return y;
        }
    }
}

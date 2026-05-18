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
 */
/**
 * Ventana única con todas las pantallas en CardLayout.
 * Pantallas: MENU, LOGIN, SIGNUP, MAIN, CUENTA, CAMBIAR_PASS, REPORTES, JUEGO.
 * Solo se usan JOptionPane para confirmaciones y avisos cortos.
 */
public class App extends JFrame {

    // ── Paleta neutra ────────────────────────────
    static final Color C_BG      = new Color(248, 248, 248);
    static final Color C_SURFACE = Color.WHITE;
    static final Color C_BORDER  = new Color(218, 218, 218);
    static final Color C_TEXT    = new Color(30, 30, 30);
    static final Color C_MUTED   = new Color(120, 120, 120);
    static final Color C_ACCENT  = new Color(50, 100, 200);      // azul neutro
    static final Color C_DANGER  = new Color(185, 40, 40);
    static final Font  FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    static final Font  FONT_BOLD = new Font("SansSerif", Font.BOLD,  13);
    static final Font  FONT_H1   = new Font("SansSerif", Font.BOLD,  22);
    static final Font  FONT_H2   = new Font("SansSerif", Font.BOLD,  17);
    static final Font  FONT_SM   = new Font("SansSerif", Font.PLAIN, 11);

    private IStorage   storage;
    private Player     loggedPlayer;
    private CardLayout cards;
    private JPanel     root;

    // Tamaño fijo (el juego empuja su propio tamaño via pack)
    private static final int W = 420, H = 520;

    public App(IStorage storage) {
        this.storage = storage;
        setTitle("Xiangqi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        cards = new CardLayout();
        root  = new JPanel(cards);
        add(root);
        buildAll();
        show("MENU");
    }

    // ── Navegación ───────────────────────────────

    private void show(String name) {
        cards.show(root, name);
        if (!name.equals("JUEGO")) {
            setSize(W, H);
            setLocationRelativeTo(null);
        }
        setVisible(true);
    }

    /** Construye o reemplaza la pantalla y navega a ella. */
    private void replace(String name, JPanel panel) {
        root.add(panel, name);
        show(name);
    }

    // ── Construcción inicial ─────────────────────

    private void buildAll() {
        root.add(buildMenu(),   "MENU");
        root.add(buildLogin(),  "LOGIN");
        root.add(buildSignup(), "SIGNUP");
    }

    // ═══════════════════════════════════════════════
    // PANTALLA: MENU INICIAL
    // ═══════════════════════════════════════════════
    private JPanel buildMenu() {
        JPanel p = centerPanel();
        p.setBorder(new EmptyBorder(70, 70, 70, 70));

        JLabel title = new JLabel("Xiangqi", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(C_TEXT);

        JLabel sub = lbl("Ajedrez Chino", C_MUTED, FONT_SM);
        sub.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnLogin  = btnPrimary("Iniciar sesión");
        JButton btnSignup = btnOutline("Crear cuenta");
        JButton btnExit   = btnLink("Salir");

        btnLogin.addActionListener(e  -> show("LOGIN"));
        btnSignup.addActionListener(e -> show("SIGNUP"));
        btnExit.addActionListener(e   -> System.exit(0));

        stack(p, title, vgap(6), sub, vgap(32),
              btnLogin, vgap(8), btnSignup, vgap(18), btnExit);
        return p;
    }

    // ═══════════════════════════════════════════════
    // PANTALLA: LOGIN
    // ═══════════════════════════════════════════════
    private JPanel buildLogin() {
        JPanel p = centerPanel();
        p.setBorder(new EmptyBorder(50, 60, 40, 60));

        JLabel title = new JLabel("Iniciar sesión", SwingConstants.CENTER);
        title.setFont(FONT_H2);
        title.setForeground(C_TEXT);

        JTextField     txtUser = field();
        JPasswordField txtPass = passField();
        JLabel         lblErr  = errLabel();

        JButton btnOk   = btnPrimary("Entrar");
        JButton btnBack = btnLink("← Volver");

        btnOk.addActionListener(e -> {
            String user = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword()).trim();
            if (user.isEmpty() || pass.isEmpty()) { lblErr.setText("Completa todos los campos."); return; }
            Player pl = storage.getPlayer(user);
            if (pl == null || !pl.getPassword().equals(pass)) { lblErr.setText("Credenciales incorrectas."); return; }
            if (!pl.isActive()) { lblErr.setText("Cuenta desactivada."); return; }
            txtUser.setText(""); txtPass.setText(""); lblErr.setText(" ");
            goMain(pl);
        });
        btnBack.addActionListener(e -> { txtUser.setText(""); txtPass.setText(""); lblErr.setText(" "); show("MENU"); });

        stack(p, title, vgap(20),
              lbl("Usuario", C_MUTED, FONT_SM), vgap(3), txtUser, vgap(12),
              lbl("Contraseña", C_MUTED, FONT_SM), vgap(3), txtPass, vgap(6),
              lblErr, vgap(6), btnOk, vgap(8), btnBack);
        return p;
    }

    // ═══════════════════════════════════════════════
    // PANTALLA: SIGNUP
    // ═══════════════════════════════════════════════
    private JPanel buildSignup() {
        JPanel p = centerPanel();
        p.setBorder(new EmptyBorder(36, 60, 30, 60));

        JLabel title = new JLabel("Crear cuenta", SwingConstants.CENTER);
        title.setFont(FONT_H2);
        title.setForeground(C_TEXT);

        JTextField     txtUser  = field();
        JPasswordField txtPass  = passField();
        JPasswordField txtPass2 = passField();
        JLabel         lblErr   = errLabel();

        JButton btnOk   = btnPrimary("Registrarse");
        JButton btnBack = btnLink("← Volver");

        btnOk.addActionListener(e -> {
            String user  = txtUser.getText().trim();
            String pass  = new String(txtPass.getPassword());
            String pass2 = new String(txtPass2.getPassword());
            if (user.isEmpty() || pass.isEmpty() || pass2.isEmpty()) { lblErr.setText("Completa todos los campos."); return; }
            if (storage.usernameExists(user))                         { lblErr.setText("Ese usuario ya existe.");    return; }
            if (pass.length() != 5 || !pass.matches("[a-zA-Z0-9]{5}")) { lblErr.setText("Contraseña: 5 caracteres alfanuméricos."); return; }
            if (!pass.equals(pass2))                                  { lblErr.setText("Las contraseñas no coinciden."); return; }
            Player nuevo = new Player(user, pass);
            storage.createPlayer(nuevo);
            txtUser.setText(""); txtPass.setText(""); txtPass2.setText(""); lblErr.setText(" ");
            goMain(nuevo);
        });
        btnBack.addActionListener(e -> { txtUser.setText(""); txtPass.setText(""); txtPass2.setText(""); lblErr.setText(" "); show("MENU"); });

        stack(p, title, vgap(18),
              lbl("Usuario", C_MUTED, FONT_SM), vgap(3), txtUser, vgap(10),
              lbl("Contraseña (5 alfanuméricos)", C_MUTED, FONT_SM), vgap(3), txtPass, vgap(10),
              lbl("Confirmar contraseña", C_MUTED, FONT_SM), vgap(3), txtPass2, vgap(5),
              lblErr, vgap(6), btnOk, vgap(8), btnBack);
        return p;
    }

    // ═══════════════════════════════════════════════
    // PANTALLA: MENÚ PRINCIPAL
    // ═══════════════════════════════════════════════
    private void goMain(Player player) {
        this.loggedPlayer = player;
        replace("MAIN", buildMain());
    }

    private JPanel buildMain() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_SURFACE);
        header.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(14, 20, 14, 20)));
        JLabel lTitle = new JLabel("Xiangqi");
        lTitle.setFont(FONT_BOLD);
        lTitle.setForeground(C_TEXT);
        JLabel lUser = new JLabel(loggedPlayer.getUsername() + " · " + loggedPlayer.getPoints() + " pts");
        lUser.setFont(FONT_SM);
        lUser.setForeground(C_MUTED);
        header.add(lTitle, BorderLayout.WEST);
        header.add(lUser,  BorderLayout.EAST);

        // Opciones
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(C_BG);
        center.setBorder(new EmptyBorder(28, 28, 28, 28));

        center.add(menuCard("Jugar",       "Nueva partida contra otro jugador",  e -> seleccionarOponente()));
        center.add(Box.createVerticalStrut(10));
        center.add(menuCard("Mi cuenta",   "Perfil, contraseña y datos",         e -> showScreen("CUENTA")));
        center.add(Box.createVerticalStrut(10));
        center.add(menuCard("Reportes",    "Ranking y mis últimas partidas",      e -> showScreen("REPORTES")));

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(C_BG);
        footer.setBorder(new EmptyBorder(0, 18, 10, 18));
        JButton btnOut = btnLink("Cerrar sesión");
        btnOut.addActionListener(e -> { loggedPlayer = null; show("MENU"); });
        footer.add(btnOut);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    // ═══════════════════════════════════════════════
    // PANTALLA: MI CUENTA
    // ═══════════════════════════════════════════════
    private JPanel buildCuenta() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.add(topBar("Mi cuenta", "MAIN"), BorderLayout.NORTH);

        JPanel body = centerPanel();
        body.setBorder(new EmptyBorder(30, 60, 30, 60));

        body.add(infoBlock());
        body.add(vgap(20));

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(C_BORDER);
        body.add(sep);
        body.add(vgap(20));

        JButton btnPass = btnPrimary("Cambiar contraseña");
        JButton btnDel  = btnDanger("Eliminar mi cuenta");

        btnPass.addActionListener(e -> { replace("CAMBIAR_PASS", buildCambiarPass()); });
        btnDel.addActionListener(e  -> eliminarCuenta());

        body.add(btnPass);
        body.add(vgap(10));
        body.add(btnDel);

        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private JPanel infoBlock() {
        JPanel block = new JPanel();
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setBackground(C_BG);
        block.add(infoRow("Usuario",       loggedPlayer.getUsername()));
        block.add(vgap(6));
        block.add(infoRow("Puntos",        loggedPlayer.getPoints() + " pts"));
        block.add(vgap(6));
        block.add(infoRow("Desde",         loggedPlayer.getJoinDate().toString()));
        block.add(vgap(6));
        block.add(infoRow("Estado",        loggedPlayer.isActive() ? "Activo" : "Inactivo"));
        return block;
    }

    private JPanel infoRow(String key, String val) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(C_BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel k = lbl(key, C_MUTED, FONT_SM);
        JLabel v = lbl(val, C_TEXT,  FONT_BOLD);
        row.add(k, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        return row;
    }

    // ═══════════════════════════════════════════════
    // PANTALLA: CAMBIAR CONTRASEÑA
    // ═══════════════════════════════════════════════
    private JPanel buildCambiarPass() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.add(topBar("Cambiar contraseña", "CUENTA"), BorderLayout.NORTH);

        JPanel body = centerPanel();
        body.setBorder(new EmptyBorder(36, 60, 36, 60));

        JPasswordField pActual = passField();
        JPasswordField pNueva  = passField();
        JPasswordField pConf   = passField();
        JLabel         lblErr  = errLabel();

        JButton btnOk = btnPrimary("Guardar cambios");
        btnOk.addActionListener(e -> {
            String actual = new String(pActual.getPassword());
            String nueva  = new String(pNueva.getPassword());
            String conf   = new String(pConf.getPassword());
            if (!loggedPlayer.getPassword().equals(actual)) { lblErr.setText("Contraseña actual incorrecta."); return; }
            if (nueva.length() != 5 || !nueva.matches("[a-zA-Z0-9]{5}")) { lblErr.setText("Nueva: 5 caracteres alfanuméricos."); return; }
            if (!nueva.equals(conf))                                       { lblErr.setText("Las contraseñas no coinciden.");      return; }
            loggedPlayer.setPassword(nueva);
            storage.updatePlayer(loggedPlayer);
            JOptionPane.showMessageDialog(this, "Contraseña actualizada.");
            pActual.setText(""); pNueva.setText(""); pConf.setText(""); lblErr.setText(" ");
            replace("CUENTA", buildCuenta());
        });

        stack(body,
              lbl("Contraseña actual", C_MUTED, FONT_SM), vgap(3), pActual, vgap(12),
              lbl("Nueva contraseña", C_MUTED, FONT_SM), vgap(3), pNueva, vgap(12),
              lbl("Confirmar nueva", C_MUTED, FONT_SM), vgap(3), pConf, vgap(6),
              lblErr, vgap(8), btnOk);

        p.add(body, BorderLayout.CENTER);
        return p;
    }

    // Eliminar cuenta (solo usa confirm dialog, no pantalla separada)
    private void eliminarCuenta() {
        JPasswordField pf = new JPasswordField(15);
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.add(new JLabel("Confirma tu contraseña:"));
        panel.add(pf);

        int r = JOptionPane.showConfirmDialog(this, panel, "Eliminar cuenta",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;

        if (!loggedPlayer.getPassword().equals(new String(pf.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Contraseña incorrecta.");
            return;
        }
        storage.deletePlayer(loggedPlayer.getUsername());
        loggedPlayer = null;
        JOptionPane.showMessageDialog(this, "Cuenta eliminada.");
        show("MENU");
    }

    // ═══════════════════════════════════════════════
    // PANTALLA: REPORTES
    // ═══════════════════════════════════════════════
    private JPanel buildReportes() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.add(topBar("Reportes", "MAIN"), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_BODY);
        tabs.setBackground(C_BG);
        tabs.addTab("Ranking",      buildRankingTab());
        tabs.addTab("Mis partidas", buildLogsTab());

        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildRankingTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        ArrayList<Player> activos = new ArrayList<>();
        for (Player pl : storage.getAllPlayers())
            if (pl.isActive()) activos.add(pl);
        ordenarPorPuntos(activos, 0);

        String[]   cols = {"#", "Usuario", "Puntos"};
        Object[][] data = new Object[activos.size()][3];
        for (int i = 0; i < activos.size(); i++) {
            data[i][0] = i + 1;
            data[i][1] = activos.get(i).getUsername();
            data[i][2] = activos.get(i).getPoints();
        }
        JTable t = new JTable(data, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        t.setFont(FONT_BODY);
        t.setRowHeight(26);
        t.getTableHeader().setFont(FONT_BOLD);
        t.getTableHeader().setBackground(new Color(235, 235, 235));
        t.setSelectionBackground(new Color(220, 230, 255));
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildLogsTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        ArrayList<String> logs = storage.getLogsByPlayer(loggedPlayer.getUsername());
        if (logs.isEmpty()) {
            JLabel vacio = new JLabel("No hay partidas registradas.", SwingConstants.CENTER);
            vacio.setFont(FONT_BODY);
            vacio.setForeground(C_MUTED);
            p.add(vacio, BorderLayout.CENTER);
            return p;
        }
        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(Color.WHITE);
        area.setBorder(new EmptyBorder(8, 8, 8, 8));
        mostrarLogs(area, logs, 0);
        p.add(new JScrollPane(area), BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════
    // JUEGO
    // ═══════════════════════════════════════════════
    public void irAMenuPrincipal(Player player) {
        this.loggedPlayer = player;
        replace("MAIN", buildMain());
        setSize(W, H);
        setLocationRelativeTo(null);
    }

    private void seleccionarOponente() {
        ArrayList<Player> todos = storage.getAllPlayers();
        ArrayList<Player> disp  = new ArrayList<>();
        for (Player pl : todos)
            if (pl.isActive() && !pl.getUsername().equalsIgnoreCase(loggedPlayer.getUsername()))
                disp.add(pl);

        if (disp.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No hay otros jugadores registrados.", "Sin oponentes", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] nombres = new String[disp.size()];
        for (int i = 0; i < disp.size(); i++)
            nombres[i] = disp.get(i).getUsername() + "  (" + disp.get(i).getPoints() + " pts)";

        JList<String> lista = new JList<>(nombres);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setSelectedIndex(0);
        lista.setFont(FONT_BODY);

        JPanel sel = new JPanel(new BorderLayout(0, 8));
        sel.add(new JLabel("Selecciona tu oponente:"), BorderLayout.NORTH);
        sel.add(new JScrollPane(lista), BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(this, sel, "Nueva partida",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION || lista.getSelectedIndex() < 0) return;

        Player oponente = disp.get(lista.getSelectedIndex());
        GamePanel gp = new GamePanel(storage, loggedPlayer, oponente, this);
        root.add(gp, "JUEGO");
        cards.show(root, "JUEGO");
        pack();
        setLocationRelativeTo(null);
    }

    // ── Helpers recursivos ───────────────────────

    private void ordenarPorPuntos(ArrayList<Player> lista, int pasada) {
        if (pasada >= lista.size() - 1) return;
        for (int i = 0; i < lista.size() - 1 - pasada; i++) {
            if (lista.get(i).getPoints() < lista.get(i + 1).getPoints()) {
                Player tmp = lista.get(i);
                lista.set(i, lista.get(i + 1));
                lista.set(i + 1, tmp);
            }
        }
        ordenarPorPuntos(lista, pasada + 1);
    }

    private void mostrarLogs(JTextArea area, ArrayList<String> logs, int index) {
        if (index >= logs.size()) return;
        area.append((index + 1) + ". " + logs.get(index) + "\n\n");
        mostrarLogs(area, logs, index + 1);
    }

    // ── TopBar compartida ────────────────────────
    /**
     * Barra superior con título y botón de volver.
     * El destino puede ser un nombre de card ("MAIN", "CUENTA")
     * o "CUENTA_REBUILD" para forzar reconstrucción.
     */
    private JPanel topBar(String title, String backTarget) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_SURFACE);
        bar.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(12, 16, 12, 16)));

        JButton btnBack = new JButton("←");
        btnBack.setFont(FONT_BOLD);
        btnBack.setForeground(C_ACCENT);
        btnBack.setBackground(C_SURFACE);
        btnBack.setBorderPainted(false);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> navigateBack(backTarget));

        JLabel lbl = new JLabel(title, SwingConstants.CENTER);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(C_TEXT);

        bar.add(btnBack, BorderLayout.WEST);
        bar.add(lbl,     BorderLayout.CENTER);
        return bar;
    }

    private void navigateBack(String target) {
        switch (target) {
            case "MAIN"   -> replace("MAIN", buildMain());
            case "CUENTA" -> replace("CUENTA", buildCuenta());
            default       -> show(target);
        }
    }

    private void showScreen(String name) {
        switch (name) {
            case "CUENTA"   -> replace("CUENTA",   buildCuenta());
            case "REPORTES" -> replace("REPORTES", buildReportes());
            default         -> show(name);
        }
    }

    // Reemplaza lambdas en buildMain para usar showScreen
    // (Nota: buildMain ya usa lambdas directas; este método no se usa externamente)

    // ── UI Kit ───────────────────────────────────

    /** Panel vertical centrado con BoxLayout. */
    private JPanel centerPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(C_BG);
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        return p;
    }

    /** Agrega componentes al panel, centrando cada uno. */
    private void stack(JPanel panel, Component... comps) {
        for (Component c : comps) {
            if (c instanceof JComponent jc) {
                jc.setAlignmentX(Component.CENTER_ALIGNMENT);
                if (jc instanceof JTextField || jc instanceof JPasswordField
                        || jc instanceof JButton || jc instanceof JLabel) {
                    jc.setMaximumSize(new Dimension(Integer.MAX_VALUE, jc.getPreferredSize().height));
                }
            }
            panel.add(c);
        }
    }

    private Component vgap(int h) { return Box.createVerticalStrut(h); }

    private JLabel lbl(String txt, Color c, Font f) {
        JLabel l = new JLabel(txt);
        l.setFont(f); l.setForeground(c);
        return l;
    }

    private JLabel errLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(FONT_SM); l.setForeground(C_DANGER);
        return l;
    }

    private JTextField field() {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY);
        f.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(7, 10, 7, 10)));
        f.setPreferredSize(new Dimension(280, 36));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return f;
    }

    private JPasswordField passField() {
        JPasswordField f = new JPasswordField();
        f.setFont(FONT_BODY);
        f.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(7, 10, 7, 10)));
        f.setPreferredSize(new Dimension(280, 36));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return f;
    }

    JButton btnPrimary(String txt) {
        JButton b = new JButton(txt);
        b.setFont(FONT_BOLD);
        b.setBackground(C_ACCENT); b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(
            new LineBorder(C_ACCENT.darker(), 1, true),
            new EmptyBorder(8, 18, 8, 18)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(280, 38));
        return b;
    }

    JButton btnOutline(String txt) {
        JButton b = new JButton(txt);
        b.setFont(FONT_BOLD);
        b.setBackground(C_SURFACE); b.setForeground(C_ACCENT);
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(
            new LineBorder(C_ACCENT, 1, true),
            new EmptyBorder(8, 18, 8, 18)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(280, 38));
        return b;
    }

    JButton btnLink(String txt) {
        JButton b = new JButton(txt);
        b.setFont(FONT_SM);
        b.setForeground(C_MUTED); b.setBackground(C_BG);
        b.setBorderPainted(false); b.setContentAreaFilled(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    JButton btnDanger(String txt) {
        JButton b = new JButton(txt);
        b.setFont(FONT_BOLD);
        b.setBackground(C_DANGER); b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(
            new LineBorder(C_DANGER.darker(), 1, true),
            new EmptyBorder(8, 18, 8, 18)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(280, 38));
        return b;
    }

    /** Card clickeable para el menú principal. */
    private JPanel menuCard(String title, String desc, ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(C_SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(C_BORDER, 1, true),
            new EmptyBorder(14, 16, 14, 12)));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        JLabel lt = lbl(title, C_TEXT, FONT_BOLD);
        JLabel ld = lbl(desc,  C_MUTED, FONT_SM);
        text.add(lt); text.add(ld);

        JLabel arrow = new JLabel("›");
        arrow.setFont(new Font("SansSerif", Font.PLAIN, 20));
        arrow.setForeground(C_MUTED);

        card.add(text,  BorderLayout.CENTER);
        card.add(arrow, BorderLayout.EAST);

        // Hacer todo el card clickeable
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.actionPerformed(null); }
            @Override public void mouseEntered(MouseEvent e) { card.setBackground(new Color(245, 248, 255)); }
            @Override public void mouseExited(MouseEvent e)  { card.setBackground(C_SURFACE); }
        };
        card.addMouseListener(ma);
        text.addMouseListener(ma);
        lt.addMouseListener(ma);
        ld.addMouseListener(ma);
        arrow.addMouseListener(ma);

        return card;
    }

}

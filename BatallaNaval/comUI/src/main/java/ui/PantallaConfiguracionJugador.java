/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import enums.ColorNave;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Pantalla del CU Configurar Jugador: el jugador escribe su nombre y elige el
 * color de sus naves. Es la vista (MVC) y se redibuja cuando el modelo cambia.
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public class PantallaConfiguracionJugador extends JFrame implements Observador {

    private static final int MAX_NOMBRE = 15;
    private static final String TEXTO_INICIAL =
            "Escribe tu nombre y elige el color de tus naves. Si no lo haces, se asignarán automáticamente.";

    private final ConfiguracionJugadorController controller;
    private final ConfiguracionJugadorModelo modelo;
    private final Runnable alTerminar;

    private final Map<ColorNave, CuadroColor> cuadros = new EnumMap<>(ColorNave.class);
    private ColorNave colorSeleccionado;
    private boolean terminada = false;

    private CampoNombre campoNombre;
    private VistaNave vistaNave;
    private JLabel lblEstado;
    private BotonRedondeado btnConfirmar;

    private static final Color COLOR_FONDO = new Color(150, 200, 240);
    private static final Color COLOR_NAVY = new Color(13, 60, 110);
    private static final Color COLOR_BARRA = new Color(13, 44, 76);
    private static final Color COLOR_AMARILLO = new Color(250, 200, 30);
    private static final Color COLOR_BOTON = new Color(240, 180, 20);
    private static final Color COLOR_GRIS = new Color(128, 128, 128);

    /**
     * @param alTerminar se ejecuta una sola vez cuando ambos jugadores terminaron
     *                   de configurarse (normalmente abre la siguiente pantalla)
     */
    public PantallaConfiguracionJugador(ConfiguracionJugadorController controller,
                                        ConfiguracionJugadorModelo modelo, Runnable alTerminar) {
        this.controller = controller;
        this.modelo = modelo;
        this.alTerminar = alTerminar;

        initUI();
        modelo.suscribir(this);
    }

    //  Construcción de la UI
    private void initUI() {
        setTitle("Configurar jugador - Batalla Naval (" + modelo.getJugadorLocal().nombre() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(COLOR_FONDO);
        main.add(crearHeader(), BorderLayout.NORTH);
        main.add(crearCuerpo(), BorderLayout.CENTER);
        main.add(crearBarraInferior(), BorderLayout.SOUTH);
        setContentPane(main);
    }

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_BARRA);
        header.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JButton btnRegresar = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = suavizar(g);
                g2.setColor(COLOR_AMARILLO);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2, cy = getHeight() / 2;
                g2.drawPolyline(new int[]{cx + 3, cx - 4, cx + 3}, new int[]{cy - 7, cy, cy + 7}, 3);
                g2.dispose();
            }
        };
        btnRegresar.setPreferredSize(new Dimension(36, 36));
        btnRegresar.setContentAreaFilled(false);
        btnRegresar.setBorderPainted(false);
        btnRegresar.setFocusPainted(false);
        btnRegresar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRegresar.setToolTipText("Salir");
        btnRegresar.addActionListener(e -> onRegresar());

        JLabel lblTitulo = new JLabel("Personalización", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Impact", Font.PLAIN, 28));
        lblTitulo.setForeground(Color.WHITE);

        // Relleno del mismo ancho que el botón para que el título quede centrado
        header.add(btnRegresar, BorderLayout.WEST);
        header.add(lblTitulo, BorderLayout.CENTER);
        header.add(Box.createHorizontalStrut(36), BorderLayout.EAST);
        return header;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel();
        cuerpo.setOpaque(false);
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));

        campoNombre = new CampoNombre(modelo.getJugadorLocal().nombre());
        campoNombre.addActionListener(e -> onConfirmar());
        Dimension dCampo = new Dimension(320, 44);
        campoNombre.setPreferredSize(dCampo);
        campoNombre.setMaximumSize(dCampo);
        campoNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        vistaNave = new VistaNave();
        Dimension dNave = new Dimension(200, 150);
        vistaNave.setPreferredSize(dNave);
        vistaNave.setMaximumSize(dNave);
        vistaNave.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel pnlColores = mostrarColores();
        pnlColores.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblEstado = new JLabel();
        lblEstado.setFont(new Font("Arial", Font.BOLD, 13));
        lblEstado.setForeground(COLOR_NAVY);
        lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);
        mostrarEstado(TEXTO_INICIAL);

        cuerpo.add(Box.createVerticalGlue());
        cuerpo.add(campoNombre);
        cuerpo.add(Box.createVerticalStrut(22));
        cuerpo.add(vistaNave);
        cuerpo.add(Box.createVerticalStrut(24));
        cuerpo.add(pnlColores);
        cuerpo.add(Box.createVerticalStrut(18));
        cuerpo.add(lblEstado);
        cuerpo.add(Box.createVerticalGlue());
        return cuerpo;
    }

    /** Construye la cuadrícula de 12 colores (6 x 2) del storyboard. */
    public JPanel mostrarColores() {
        JPanel pnl = new JPanel(new GridLayout(2, 6, 16, 16));
        pnl.setOpaque(false);
        Dimension d = new Dimension(6 * 56 + 5 * 16, 2 * 56 + 16);
        pnl.setPreferredSize(d);
        pnl.setMaximumSize(d);
        for (ColorNave c : ColorNave.values()) {
            CuadroColor cuadro = new CuadroColor(c);
            cuadros.put(c, cuadro);
            pnl.add(cuadro);
        }
        return pnl;
    }

    private JPanel crearBarraInferior() {
        JPanel barra = new JPanel(new GridBagLayout());
        barra.setBackground(COLOR_BARRA);
        barra.setPreferredSize(new Dimension(0, 80));

        btnConfirmar = new BotonRedondeado("Confirmar configuración", COLOR_BOTON, 40);
        btnConfirmar.setFont(new Font("Impact", Font.PLAIN, 22));
        btnConfirmar.setPreferredSize(new Dimension(320, 48));
        btnConfirmar.addActionListener(e -> onConfirmar());

        barra.add(btnConfirmar);
        return barra;
    }

    //  Observador del modelo
    @Override
    public void actualizar() {
        if (terminada) return;

        if (modelo.isConfiguracionCompleta()) {
            terminada = true;
            dispose();
            alTerminar.run();
        } else if (modelo.isEsperando()) {
            mostrarEsperando();
        } else if (modelo.isRivalConfirmo()) {
            mostrarRivalConfirmo();
        }
    }

    //  Acciones del jugador
    public void onSeleccionarColor(ColorNave color) {
        if (modelo.isEsperando()) return;
        // Volver a pulsar el color elegido lo quita (equivale a "no selecciona ningún color")
        colorSeleccionado = (colorSeleccionado == color) ? null : color;
        for (CuadroColor c : cuadros.values()) {
            c.setSeleccionado(c.color == colorSeleccionado);
        }
        vistaNave.setColor(colorSeleccionado == null ? null : PaletaColores.colorDe(colorSeleccionado));
    }

    public void onConfirmar() {
        if (modelo.isEsperando()) return;
        String nombre = campoNombre.getText().trim();
        String color = colorSeleccionado != null ? colorSeleccionado.name() : null;
        controller.alConfirmar(nombre, color);
    }

    private void onRegresar() {
        int op = JOptionPane.showConfirmDialog(this,
                "¿Deseas salir? Se perderá la configuración de tu jugador.",
                "Salir", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (op == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    //  Respuestas de la vista
    public void mostrarEsperando() {
        campoNombre.setEditable(false);
        campoNombre.setFocusable(false);
        btnConfirmar.setText("Esperando al oponente...");
        btnConfirmar.setColorFondo(COLOR_GRIS);
        btnConfirmar.setEnabled(false);
        mostrarEstado(modelo.isRivalConfirmo()
                ? "Tu rival ya confirmó. Preparando la partida..."
                : "Configuración enviada. Esperando a que tu rival confirme la suya...");
    }

    public void mostrarRivalConfirmo() {
        mostrarEstado("Tu rival ya confirmó su configuración. Solo faltas tú.");
    }

    private void mostrarEstado(String texto) {
        lblEstado.setText("<html><div style='text-align:center;width:560px'>" + texto + "</div></html>");
    }

    private static Graphics2D suavizar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    // Componentes internos

    /** Campo de texto con el nombre por defecto como sugerencia y límite de longitud. */
    private static class CampoNombre extends JTextField {
        private final String sugerencia;

        CampoNombre(String sugerencia) {
            this.sugerencia = sugerencia;
            setFont(new Font("Arial", Font.BOLD, 18));
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_AMARILLO, 3, true),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));
            ((AbstractDocument) getDocument()).setDocumentFilter(new DocumentFilter() {
                @Override
                public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attr)
                        throws BadLocationException {
                    replace(fb, offset, 0, texto, attr);
                }

                @Override
                public void replace(FilterBypass fb, int offset, int largo, String texto, AttributeSet attr)
                        throws BadLocationException {
                    if (texto == null) texto = "";
                    int cabe = MAX_NOMBRE - (fb.getDocument().getLength() - largo);
                    if (cabe <= 0) return;
                    super.replace(fb, offset, largo, texto.length() > cabe ? texto.substring(0, cabe) : texto, attr);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = suavizar(g);
                g2.setFont(getFont());
                g2.setColor(new Color(150, 150, 150));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(sugerencia, (getWidth() - fm.stringWidth(sugerencia)) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }

    /** Cuadro de color seleccionable de la cuadrícula. */
    private class CuadroColor extends JComponent {
        final ColorNave color;
        private boolean seleccionado = false;

        CuadroColor(ColorNave color) {
            this.color = color;
            setPreferredSize(new Dimension(56, 56));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(color.name().substring(0, 1) + color.name().substring(1).toLowerCase());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onSeleccionarColor(CuadroColor.this.color);
                }
            });
        }

        void setSeleccionado(boolean seleccionado) {
            this.seleccionado = seleccionado;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suavizar(g);
            int w = getWidth(), h = getHeight();
            int margen = seleccionado ? 3 : 7; // el elegido se ve más grande
            RoundRectangle2D r = new RoundRectangle2D.Double(margen, margen, w - 2 * margen - 1, h - 2 * margen - 1, 12, 12);
            g2.setColor(PaletaColores.colorDe(color));
            g2.fill(r);
            if (seleccionado) {
                g2.setStroke(new BasicStroke(4f));
                g2.setColor(Color.WHITE);
                g2.draw(r);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(COLOR_NAVY);
                g2.draw(new RoundRectangle2D.Double(margen - 3, margen - 3, w - 2 * margen + 5, h - 2 * margen + 5, 16, 16));
            }
            g2.dispose();
        }
    }

    /** Vista previa de una nave pintada con el color elegido (sin color: contorno sobre blanco). */
    private static class VistaNave extends JComponent {
        private Color color;

        void setColor(Color color) {
            this.color = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suavizar(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(245, 245, 245));
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 18, 18));

            Color relleno = color != null ? color : Color.WHITE;
            Color contorno = new Color(30, 30, 30);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Path2D casco = new Path2D.Double();
            casco.moveTo(w * 0.10, h * 0.56);
            casco.lineTo(w * 0.90, h * 0.56);
            casco.lineTo(w * 0.80, h * 0.74);
            casco.lineTo(w * 0.20, h * 0.74);
            casco.closePath();

            RoundRectangle2D cabina = new RoundRectangle2D.Double(w * 0.34, h * 0.38, w * 0.32, h * 0.18, 6, 6);
            RoundRectangle2D puente = new RoundRectangle2D.Double(w * 0.45, h * 0.24, w * 0.12, h * 0.14, 5, 5);
            RoundRectangle2D torreta = new RoundRectangle2D.Double(w * 0.17, h * 0.45, w * 0.15, h * 0.11, 8, 8);

            for (java.awt.Shape forma : new java.awt.Shape[]{casco, cabina, puente, torreta}) {
                g2.setColor(relleno);
                g2.fill(forma);
                g2.setColor(contorno);
                g2.draw(forma);
            }
            g2.drawLine((int) (w * 0.17), (int) (h * 0.49), (int) (w * 0.07), (int) (h * 0.45)); // cañón

            g2.setColor(new Color(80, 130, 190));
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D olas = new Path2D.Double();
            olas.moveTo(w * 0.10, h * 0.84);
            for (int i = 0; i < 4; i++) {
                double x0 = w * (0.10 + i * 0.20);
                olas.quadTo(x0 + w * 0.05, h * 0.78, x0 + w * 0.10, h * 0.84);
                olas.quadTo(x0 + w * 0.15, h * 0.90, x0 + w * 0.20, h * 0.84);
            }
            g2.draw(olas);
            g2.dispose();
        }
    }

    private static class BotonRedondeado extends JButton {
        private Color colorFondo;
        private final int radio;

        BotonRedondeado(String texto, Color colorFondo, int radio) {
            super(texto);
            this.colorFondo = colorFondo;
            this.radio = radio;
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void setColorFondo(Color c) {
            this.colorFondo = c;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = suavizar(g);
            Color c = getModel().isPressed() ? colorFondo.darker() : colorFondo;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
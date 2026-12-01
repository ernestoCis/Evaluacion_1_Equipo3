/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 *
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public class FrameInicio extends JFrame {

    private JButton btnJugar;

    public FrameInicio() {
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Batalla Naval - Inicio");
        setSize(800, 560);
        setMinimumSize(new Dimension(680, 480));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        JPanel panelMarcoExterior = new JPanel(new BorderLayout());
        panelMarcoExterior.setBackground(new Color(15, 77, 128));
        panelMarcoExterior.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        PanelFondoNaval panelContenido = new PanelFondoNaval("/images/fondo_inicio.png");
        panelContenido.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel lblBatalla = new JLabel("Batalla", SwingConstants.CENTER);
        lblBatalla.setFont(obtenerFuenteTitulo(54));
        lblBatalla.setForeground(Color.WHITE);
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 0, 0, 0);
        panelContenido.add(lblBatalla, gbc);

        JLabel lblNaval = new JLabel("Naval", SwingConstants.CENTER);
        lblNaval.setFont(obtenerFuenteTitulo(54));
        lblNaval.setForeground(Color.WHITE);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 22, 0);
        panelContenido.add(lblNaval, gbc);

        btnJugar = new BotonJugar("Jugar");
        btnJugar.setPreferredSize(new Dimension(190, 38));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        panelContenido.add(btnJugar, gbc);

        panelMarcoExterior.add(panelContenido, BorderLayout.CENTER);
        add(panelMarcoExterior, BorderLayout.CENTER);
    }

    private Font obtenerFuenteTitulo(int tamano) {
        Font fuente = new Font("Impact", Font.BOLD, tamano);
        if (!fuente.getFamily().equalsIgnoreCase("Impact")) {
            fuente = new Font("SansSerif", Font.BOLD, tamano);
        }
        return fuente;
    }

    /**
     * Getter expuesto para conectar el controlador en el siguiente paso.
     */
    public JButton getBtnJugar() {
        return btnJugar;
    }

    private static class PanelFondoNaval extends JPanel {

        private Image imagenFondo;

        public PanelFondoNaval(String rutaRecurso) {
            URL url = getClass().getResource(rutaRecurso);
            if (url != null) {
                this.imagenFondo = new ImageIcon(url).getImage();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (imagenFondo != null) {
                g2.drawImage(imagenFondo, 0, 0, w, h, this);
            } else {
                dibujarEscenaNavalRespaldo(g2, w, h);
            }

            g2.dispose();
        }

        private void dibujarEscenaNavalRespaldo(Graphics2D g2, int w, int h) {
            int horizonte = (int) (h * 0.60);

            GradientPaint cielo = new GradientPaint(
                    0, 0, new Color(7, 27, 68),
                    0, horizonte, new Color(21, 58, 122)
            );
            g2.setPaint(cielo);
            g2.fillRect(0, 0, w, horizonte);

            GradientPaint mar = new GradientPaint(
                    0, horizonte, new Color(10, 38, 86),
                    0, h, new Color(4, 18, 48)
            );
            g2.setPaint(mar);
            g2.fillRect(0, horizonte, w, h - horizonte);

            g2.setColor(new Color(6, 20, 48));
            dibujarSiluetaBarco(g2, (int) (w * 0.14), horizonte, 1);
            dibujarSiluetaBarco(g2, (int) (w * 0.86), horizonte, -1);

            g2.setColor(new Color(28, 76, 148, 90));
            for (int y = horizonte + 12; y < h; y += 16) {
                g2.drawLine(0, y, w, y);
            }
        }

        private void dibujarSiluetaBarco(Graphics2D g2, int centroX, int horizonteY, int dir) {
            int[] xCasco = {
                centroX - 75 * dir, centroX + 80 * dir,
                centroX + 62 * dir, centroX - 65 * dir
            };
            int[] yCasco = {
                horizonteY - 14, horizonteY - 14,
                horizonteY + 4, horizonteY + 4
            };
            g2.fillPolygon(xCasco, yCasco, 4);

            g2.fillRect(centroX - 30 * dir, horizonteY - 34, 48, 20);
            g2.fillRect(centroX - 18 * dir, horizonteY - 54, 24, 20);
            g2.fillRect(centroX - 8 * dir, horizonteY - 76, 4, 22);
            g2.fillRect(centroX - 18 * dir, horizonteY - 68, 24, 3);
        }
    }

    private static class BotonJugar extends JButton {

        private final Color colorNormal = new Color(240, 120, 48);
        private final Color colorHover = new Color(248, 138, 68);
        private final Color colorPresionado = new Color(214, 98, 32);
        private final Color colorBorde = new Color(128, 178, 66);
        private Color colorActual = colorNormal;

        public BotonJugar(String texto) {
            super(texto);
            setFont(new Font("SansSerif", Font.BOLD, 15));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    colorActual = colorHover;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    colorActual = colorNormal;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    colorActual = colorPresionado;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    colorActual = contains(e.getPoint()) ? colorHover : colorNormal;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int arc = 18;
            g2.setColor(colorActual);
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);

            g2.setColor(colorBorde);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public void alPresionarJugar(Runnable accion) {
        btnJugar.addActionListener(e -> {
            dispose();
            if (accion != null) {
                accion.run();
            }
        });
    }
}

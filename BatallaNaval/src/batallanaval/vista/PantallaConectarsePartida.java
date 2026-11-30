package batallanaval.vista;

import batallanaval.controlador.ControlJuego;
import batallanaval.modelo.Evento;
import batallanaval.modelo.IObserver;
import batallanaval.modelo.RolJugador;
import batallanaval.util.Ip;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/** «boundary» Pantalla donde el jugador crea una partida o se une con la IP del anfitrión. */
public class PantallaConectarsePartida extends JFrame implements IObserver {

    private final ControlJuego controlador;
    private volatile String ipHost;
    private volatile RolJugador rol;
    private String mensaje;

    private final JTextField txtIp = new JTextField();
    private final JButton btnCrear = new JButton("Crear partida (anfitrión)");
    private final JButton btnUnirse = new JButton("Unirse a partida");
    private final JLabel lblMensaje = new JLabel(" ", SwingConstants.CENTER);

    public PantallaConectarsePartida(ControlJuego controlador) {
        super("Batalla Naval - Conectarse a partida");
        this.controlador = controlador;
        construirInterfaz();
    }

    // ---- acciones del jugador (mensajes de la secuencia) ----

    public void seleccionarCrearPartida(RolJugador rol, String ip) {
        this.rol = rol;
        this.ipHost = ip;
        controlador.solicitarCrearPartida(rol, ip);
    }

    public void unirsePartida(String ip) {
        this.rol = RolJugador.INVITADO;
        this.ipHost = ip;
        mostrarMensaje("Conectando con " + ip + "...");
        controlador.solicitarUnirse(ip);
    }

    // ---- Observer: lo llaman Partida y Conexion ----

    @Override
    public void actualizar(Evento ev) {
        switch (ev) {
            case ESPERANDO -> mostrarMensaje("Esperando rival... tu IP: " + ipHost);
            case JUGADOR_CONECTADO -> {
                // la conexión ya existe; el mensaje final llega con JUGADOR_EN_PARTIDA
            }
            case JUGADOR_EN_PARTIDA -> mostrarMensaje("Partida lista");
            case ERROR_CONEXION -> {
                if (rol == RolJugador.ANFITRION) {
                    mostrarMensaje("No se pudo iniciar el servidor: el puerto está ocupado");
                } else {
                    mostrarMensaje("No se encontró al anfitrión, revisa la IP o que la partida no esté llena");
                }
                habilitarBotones(true);
            }
        }
    }

    public void mostrarMensaje(String texto) {
        this.mensaje = texto;
        SwingUtilities.invokeLater(() -> lblMensaje.setText(texto));
    }

    // ---- construcción de la interfaz ----

    private void construirInterfaz() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(btnCrear);
        panel.add(new JLabel("IP del anfitrión:", SwingConstants.CENTER));
        panel.add(txtIp);
        panel.add(btnUnirse);
        panel.add(lblMensaje);
        add(panel, BorderLayout.CENTER);

        btnCrear.addActionListener(e -> {
            habilitarBotones(false);
            hilo(() -> seleccionarCrearPartida(RolJugador.ANFITRION, Ip.obtenerIpLocal()));
        });
        btnUnirse.addActionListener(e -> {
            String ip = txtIp.getText().trim();
            if (ip.isEmpty()) {
                mostrarMensaje("Ingresa la IP del anfitrión");
                return;
            }
            habilitarBotones(false);
            hilo(() -> unirsePartida(ip));
        });

        setSize(380, 300);
        setLocationRelativeTo(null);
    }

    /** La red puede tardar, así que se ejecuta fuera del hilo de la interfaz. */
    private void hilo(Runnable tarea) {
        Thread t = new Thread(tarea, "accion-jugador");
        t.setDaemon(true);
        t.start();
    }

    private void habilitarBotones(boolean habilitar) {
        SwingUtilities.invokeLater(() -> {
            btnCrear.setEnabled(habilitar);
            btnUnirse.setEnabled(habilitar);
            txtIp.setEnabled(habilitar);
        });
    }
}

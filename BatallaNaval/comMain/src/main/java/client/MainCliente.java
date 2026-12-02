package client;

import application.ControlJuegoCliente;
import dtos.JugadorDTO;
import dtos.NaveDTO;
import enums.ColorNave;
import enums.Orientacion;
import enums.TipoNave;
import eventbus.EventBus;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import red.GestorRedSocket;
import red.ISocket;
import ui.FrameInicio;
import ui.PantallaColocarNaves;
import ui.AlertasView;
import ui.ConfiguracionJugadorController;
import ui.ConfiguracionJugadorHandler;
import ui.ConfiguracionJugadorModelo;
import ui.PantallaConfiguracionJugador;
import ui.PantallaDisparar;

/**
 * Punto de entrada del PC Jugador 2 (cliente de socket). No contiene el
 * dominio: cada acción se envía al servidor como evento de solicitud, y la
 * pantalla se actualiza con la respuesta.
 *
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public class MainCliente {

    private static final int PUERTO_TCP = 5000;

    public static void main(String[] args) {
        mostrarInicioCliente();
    }

    private static void mostrarInicioCliente() {
        SwingUtilities.invokeLater(() -> {
            FrameInicio frameInicio = new FrameInicio();
            frameInicio.setTitle("Batalla Naval - Jugador 2 (Cliente)");

            frameInicio.alPresionarJugar(() -> {
                new Thread(MainCliente::iniciarFlujoNormalCliente).start();
            });

            frameInicio.setVisible(true);
        });
    }

    private static void iniciarFlujoNormalCliente() {
        SwingUtilities.invokeLater(() -> {
            String ipServidor = JOptionPane.showInputDialog(null, "Ingresa la IP del PC Jugador 1 (Servidor):", "127.0.0.1");
            if (ipServidor == null || ipServidor.isBlank()) {
                System.exit(0);
            }

            EventBus eventBus = new EventBus();
            ISocket gestorRed = new GestorRedSocket(eventBus, eventBus);

            JugadorDTO j2 = new JugadorDTO("J2", "Jugador 2", ColorNave.ROJO.name(), 0);
            gestorRed.setIdJugadorLocal(j2.id());
            ControlJuegoCliente controlJuego = new ControlJuegoCliente(j2, eventBus, eventBus);

            Runnable volverAInicio = () -> {
                try {
                    gestorRed.cerrar();
                } catch (Exception ignored) {
                }
                mostrarInicioCliente();
            };

            // CU Configurar Jugador: se crea después de ControlJuegoCliente para que sus DTO se
            // actualicen primero. Al confirmar, se pasa a CU Colocar Naves.
            ConfiguracionJugadorModelo modeloConfig = new ConfiguracionJugadorModelo(controlJuego.getJugadorLocalDTO());
            ConfiguracionJugadorController controllerConfig = new ConfiguracionJugadorController(controlJuego, modeloConfig);
            new ConfiguracionJugadorHandler(controllerConfig, eventBus);
            PantallaConfiguracionJugador pantallaConfig = new PantallaConfiguracionJugador(
                    controllerConfig, modeloConfig, () -> abrirPantallaColocarNaves(controlJuego, eventBus, volverAInicio));

            final String hostFinal = ipServidor.trim();
            new Thread(() -> {
                try {
                    // Primero conectar: sin conexión no hay quién valide la configuración ni la colocación
                    gestorRed.conectarCliente(hostFinal, PUERTO_TCP);
                    // Se une antes de configurar, para que el Servidor ya tenga al Jugador 2 registrado
                    controlJuego.unirseAPartida();
                    SwingUtilities.invokeLater(() -> pantallaConfig.setVisible(true));
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null,
                                "No se pudo conectar al servidor: " + ex.getMessage(), "Error Red", JOptionPane.ERROR_MESSAGE);
                        mostrarInicioCliente();
                    });
                }
            }, "Hilo-Cliente-TCP").start();
        });
    }

    // CU Colocar Naves; al iniciar la partida esta pantalla abre PantallaDisparar
    private static void abrirPantallaColocarNaves(ControlJuegoCliente controlJuego, EventBus eventBus, Runnable volverAInicio) {
        PantallaColocarNaves pantalla = new PantallaColocarNaves(controlJuego, eventBus, false);
        pantalla.setAlVolverAInicio(volverAInicio);
        pantalla.setVisible(true);
    }
}
package server;

import application.ControlJuegoServidor;
import application.IControlJuego;
import enums.ColorNave;
import eventbus.EventBus;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.aggregate.Partida;
import model.entity.Jugador;
import red.GestorRedSocket;
import red.ISocket;
import ui.ConfiguracionJugadorController;
import ui.ConfiguracionJugadorHandler;
import ui.ConfiguracionJugadorModelo;
import ui.FrameInicio;
import ui.PantallaColocarNaves;
import ui.PantallaConfiguracionJugador;

/**
 * Punto de entrada del PC Jugador 1 (servidor de socket). Contiene el dominio,
 * así que valida tanto sus propias acciones como las del Jugador 2, que llegan
 * por red como eventos de solicitud.
 *
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public class MainServidor {

    /**
     * Puerto TCP en el que el servidor espera la conexión del Jugador 2.
     */
    private static final int PUERTO_TCP = 5000;

    public static void main(String[] args) {
        mostrarInicioServidor();
    }

    private static void mostrarInicioServidor() {
        SwingUtilities.invokeLater(() -> {
            FrameInicio frameInicio = new FrameInicio();
            frameInicio.setTitle("Batalla Naval - Jugador 1 (Servidor)");

            frameInicio.alPresionarJugar(() -> {
                new Thread(MainServidor::iniciarFlujoNormalServidor).start();
            });

            frameInicio.setVisible(true);
        });
    }

    /**
     * Crea el bus de eventos, la red, la partida con el Jugador 1 y su control;
     * abre la pantalla de configurar jugador (que al confirmar pasa a colocar
     * naves) y espera la conexión del Jugador 2 en un hilo aparte.
     */
    private static void iniciarFlujoNormalServidor() {
        SwingUtilities.invokeLater(() -> {
            EventBus eventBus = new EventBus();
            ISocket gestorRed = new GestorRedSocket(eventBus, eventBus);

            Partida partida = new Partida();
            Jugador j1 = new Jugador("J1", "Jugador 1", ColorNave.AZUL.name());   // crea sus 11 naves sin colocar
            partida.agregarJugador(j1);
            gestorRed.setIdJugadorLocal(j1.getId());

            IControlJuego controlJuego = new ControlJuegoServidor(partida, j1.getId(), eventBus, eventBus);

            Runnable volverAInicio = () -> {
                try {
                    gestorRed.cerrar();
                } catch (Exception ignored) {
                }
                mostrarInicioServidor();
            };

            // CU Configurar Jugador: primero se configura el jugador y al confirmar se pasa a
            // CU Colocar Naves (así sus DTO ya tienen el nombre y color definitivos).
            ConfiguracionJugadorModelo modeloConfig = new ConfiguracionJugadorModelo(controlJuego.getJugadorLocalDTO());
            ConfiguracionJugadorController controllerConfig = new ConfiguracionJugadorController(controlJuego, modeloConfig);
            new ConfiguracionJugadorHandler(controllerConfig, eventBus);
            PantallaConfiguracionJugador pantallaConfig = new PantallaConfiguracionJugador(
                    controllerConfig, modeloConfig, () -> abrirPantallaColocarNaves(controlJuego, eventBus, volverAInicio));
            pantallaConfig.setVisible(true);

            new Thread(() -> {
                try {
                    gestorRed.iniciarServidor(PUERTO_TCP);
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                            pantallaConfig, "Error al iniciar servidor: " + ex.getMessage(), "Error Red", JOptionPane.ERROR_MESSAGE
                    ));
                }
            }, "Hilo-Servidor-TCP").start();
        });
    }

    // CU Colocar Naves; al iniciar la partida esta pantalla abre PantallaDisparar
    private static void abrirPantallaColocarNaves(IControlJuego controlJuego, EventBus eventBus, Runnable volverAInicio) {
        PantallaColocarNaves pantalla = new PantallaColocarNaves(controlJuego, eventBus, true);
        pantalla.setAlVolverAInicio(volverAInicio);
        pantalla.setVisible(true);
    }
}
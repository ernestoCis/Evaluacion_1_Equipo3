package client;

import application.ControlJuegoCliente;
import dtos.JugadorDTO;
import eventbus.EventBus;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import red.GestorRedSocket;
import red.ISocket;
import ui.FrameInicio;
import ui.PantallaColocarNaves;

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

            JugadorDTO j2 = new JugadorDTO("J2", "Jugador 2", "#C82828", 0);
            gestorRed.setIdJugadorLocal(j2.id());
            ControlJuegoCliente controlJuego = new ControlJuegoCliente(j2, eventBus, eventBus);

            Runnable volverAInicio = () -> {
                try {
                    gestorRed.cerrar();
                } catch (Exception ignored) {
                }
                mostrarInicioCliente();
            };

            final String hostFinal = ipServidor.trim();
            new Thread(() -> {
                try {
                    // Primero conectar: sin conexión no hay quién valide la colocación
                    gestorRed.conectarCliente(hostFinal, PUERTO_TCP);
                    SwingUtilities.invokeLater(() -> {
                        // CU Colocar Naves; al iniciar la partida esta pantalla abre PantallaDisparar
                        PantallaColocarNaves pantalla = new PantallaColocarNaves(controlJuego, eventBus, false);
                        pantalla.setAlVolverAInicio(volverAInicio);
                        pantalla.setVisible(true);
                        controlJuego.unirseAPartida();
                    });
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
}
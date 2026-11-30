package batallanaval;

import batallanaval.controlador.ControlJuego;
import batallanaval.modelo.Conexion;
import batallanaval.modelo.Partida;
import batallanaval.vista.PantallaConectarsePartida;

import javax.swing.SwingUtilities;

/** Arma el sistema (MVC) y registra a los observers de Partida y Conexion. */
public class Main {

    public static final int PUERTO = 5000;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Partida partida = new Partida();
            Conexion conexion = new Conexion(PUERTO);
            ControlJuego controlador = new ControlJuego(partida, conexion);
            PantallaConectarsePartida pantalla = new PantallaConectarsePartida(controlador);

            // la vista primero, para que vea los eventos en el orden en que ocurren
            conexion.agregarObservador(pantalla);
            conexion.agregarObservador(controlador);
            partida.agregarObservador(pantalla);

            pantalla.setVisible(true);
        });
    }
}

package batallanaval.controlador;

import batallanaval.modelo.Conexion;
import batallanaval.modelo.Evento;
import batallanaval.modelo.IObserver;
import batallanaval.modelo.Jugador;
import batallanaval.modelo.Partida;
import batallanaval.modelo.RolJugador;
import batallanaval.util.Ip;

/**
 * «control» Coordina a Partida y Conexion, que no se conocen entre sí.
 * Es observer de Conexion: cuando la conexión queda establecida (JUGADOR_CONECTADO)
 * arma la Partida con los dos jugadores. A la vista no le habla: eso lo hace el Observer.
 */
public class ControlJuego implements IObserver {

    private final Partida partida;
    private final Conexion conexion;
    private volatile RolJugador rol;
    private volatile String ipHost;

    public ControlJuego(Partida partida, Conexion conexion) {
        this.partida = partida;
        this.conexion = conexion;
    }

    /** Anfitrión: crea la partida, se agrega como primer jugador e inicia el servidor. */
    public void solicitarCrearPartida(RolJugador rol, String ip) {
        this.rol = rol;
        this.ipHost = ip;
        partida.crearPartida();
        partida.agregarJugador(new Jugador(ip, rol));
        conexion.iniciarServidor();
    }

    /** Invitado: se conecta a la IP del anfitrión. El resto ocurre al recibir JUGADOR_CONECTADO. */
    public void solicitarUnirse(String ip) {
        this.rol = RolJugador.INVITADO;
        this.ipHost = ip;
        conexion.conectarJugador(ip);
    }

    /** Observer de Conexion. Solo reacciona a JUGADOR_CONECTADO. */
    @Override
    public void actualizar(Evento ev) {
        if (ev != Evento.JUGADOR_CONECTADO) {
            return;
        }
        if (rol == RolJugador.ANFITRION) {
            // el anfitrión ya está en la partida: entra el rival y la partida queda llena
            partida.agregarJugador(new Jugador(conexion.getIpRival(), RolJugador.INVITADO));
        } else if (rol == RolJugador.INVITADO) {
            // el invitado arma su copia de la partida: anfitrión primero y luego él mismo
            partida.crearPartida();
            partida.agregarJugador(new Jugador(ipHost, RolJugador.ANFITRION));
            partida.agregarJugador(new Jugador(Ip.obtenerIpLocal(), RolJugador.INVITADO));
        }
    }
}

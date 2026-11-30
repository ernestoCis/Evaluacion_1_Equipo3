package batallanaval.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * «entity» La partida. Su EstadoPartida decide si todavía se puede entrar:
 * <ul>
 *   <li>NO_CREADA: no existe todavía; no admite jugadores.</li>
 *   <li>CREADA: creada y esperando rival; admite jugadores mientras haya cupo.</li>
 *   <li>EN_CURSO: ya tiene sus 2 jugadores, la partida inició; no admite a nadie más.</li>
 * </ul>
 * Cuando la partida queda llena (pasa a EN_CURSO) avisa JUGADOR_EN_PARTIDA a sus observadores.
 */
public class Partida implements IObservable {

    private EstadoPartida estado;
    private final int maxJugadores;
    private final List<Jugador> jugadores;
    private final List<IObserver> observadores;

    public Partida() {
        this.estado = EstadoPartida.NO_CREADA;
        this.maxJugadores = 2;
        this.jugadores = new ArrayList<>();
        this.observadores = new CopyOnWriteArrayList<>();
    }

    /** Crea (o reinicia) la partida: sin jugadores y esperando rival. */
    public synchronized void crearPartida() {
        jugadores.clear();
        estado = EstadoPartida.CREADA;
    }

    /**
     * Agrega al jugador solo si la partida está CREADA y todavía hay cupo.
     * Al entrar el último jugador la partida pasa a EN_CURSO y se avisa JUGADOR_EN_PARTIDA.
     */
    public synchronized void agregarJugador(Jugador jugador) {
        if (estado != EstadoPartida.CREADA || estaLlena()) {
            return;
        }
        jugadores.add(jugador);
        if (estaLlena()) {
            estado = EstadoPartida.EN_CURSO;
            for (IObserver obs : observadores) {
                notificarObservador(obs);
            }
        }
    }

    public synchronized boolean estaLlena() {
        return jugadores.size() >= maxJugadores;
    }

    public synchronized EstadoPartida getEstado() {
        return estado;
    }

    @Override
    public void agregarObservador(IObserver obs) {
        observadores.add(obs);
    }

    @Override
    public void eliminarObservador(IObserver obs) {
        observadores.remove(obs);
    }

    /** El único evento que emite una Partida es que ya están los dos jugadores. */
    @Override
    public void notificarObservador(IObserver obs) {
        obs.actualizar(Evento.JUGADOR_EN_PARTIDA);
    }
}

package batallanaval.modelo;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * «entity» Estado de la conexión de red. Usa el componente Red para los sockets.
 * El evento que notifica se deduce de su estado:
 * <ul>
 *   <li>conectada: JUGADOR_CONECTADO</li>
 *   <li>servidor iniciado y sin rival todavía: ESPERANDO</li>
 *   <li>ninguna de las dos: ERROR_CONEXION</li>
 * </ul>
 */
public class Conexion implements IObservable {

    private String ipHost;
    private final int puerto;
    private boolean conectada;
    private final List<IObserver> observadores;
    private final Red red;
    private boolean servidorIniciado;
    private String ipRival;

    public Conexion(int puerto) {
        this.puerto = puerto;
        this.observadores = new CopyOnWriteArrayList<>();
        this.red = new Red(puerto, this);
    }

    /** Anfitrión: abre el servidor y avisa ESPERANDO (o ERROR_CONEXION si no pudo). */
    public synchronized void iniciarServidor() {
        servidorIniciado = red.abrirServidor();
        notificarTodos();
    }

    /** Invitado: se conecta al anfitrión y avisa JUGADOR_CONECTADO (o ERROR_CONEXION). */
    public synchronized void conectarJugador(String ip) {
        this.ipHost = ip;
        this.conectada = red.abrirConexion(ip);
        notificarTodos();
    }

    /** Lo llama Red en el anfitrión cuando el servidor acepta al rival. */
    public synchronized void rivalConectado(String ip) {
        this.ipRival = ip;
        this.conectada = true;
        notificarTodos();
    }

    public synchronized String getIpRival() {
        return ipRival;
    }

    @Override
    public void agregarObservador(IObserver obs) {
        observadores.add(obs);
    }

    @Override
    public void eliminarObservador(IObserver obs) {
        observadores.remove(obs);
    }

    @Override
    public synchronized void notificarObservador(IObserver obs) {
        Evento ev;
        if (conectada) {
            ev = Evento.JUGADOR_CONECTADO;
        } else if (servidorIniciado) {
            ev = Evento.ESPERANDO;
        } else {
            ev = Evento.ERROR_CONEXION;
        }
        obs.actualizar(ev);
    }

    private void notificarTodos() {
        for (IObserver obs : observadores) {
            notificarObservador(obs);
        }
    }
}

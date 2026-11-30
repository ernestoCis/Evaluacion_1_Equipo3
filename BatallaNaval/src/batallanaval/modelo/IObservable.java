package batallanaval.modelo;

/** «interface» Entidad que puede ser observada (Partida y Conexion). */
public interface IObservable {

    void agregarObservador(IObserver obs);

    void eliminarObservador(IObserver obs);

    /** Le avisa a un observador el último evento ocurrido: obs.actualizar(evento). */
    void notificarObservador(IObserver obs);
}

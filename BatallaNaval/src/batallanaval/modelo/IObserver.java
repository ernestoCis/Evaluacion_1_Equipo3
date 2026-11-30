package batallanaval.modelo;

/** «interface» Quien quiere enterarse de los cambios de una entidad (la vista). */
public interface IObserver {

    void actualizar(Evento ev);
}

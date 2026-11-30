/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package events;

/**
 * Solicitud del cliente para configurar su nombre y color en el servidor.
 * Un nombre vacío o un color nulo significan "usar el valor por defecto".
 *
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public record SolicitudConfigurarJugadorEvent(
        String idJugador,
        String nombre,
        String color,
        long timestamp,
        boolean esRemoto
) implements DomainEvent {

    public SolicitudConfigurarJugadorEvent(String idJugador, String nombre, String color) {
        this(idJugador, nombre, color, System.currentTimeMillis(), false);
    }

    @Override
    public DomainEvent comoRemoto() {
        return new SolicitudConfigurarJugadorEvent(idJugador, nombre, color, timestamp, true);
    }
}
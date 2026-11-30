/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package events;

/**
 * Avisa que un jugador ya confirmó su configuración (para el mensaje
 * "tu rival ya confirmó"). No lleva datos: el nombre y color finales
 * viajan hasta que ambos confirmen, en ConfiguracionCompletaEvent.
 *
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public record JugadorConfiguradoEvent(
        String idJugador,
        long timestamp,
        boolean esRemoto
) implements DomainEvent {

    public JugadorConfiguradoEvent(String idJugador) {
        this(idJugador, System.currentTimeMillis(), false);
    }

    @Override
    public DomainEvent comoRemoto() {
        return new JugadorConfiguradoEvent(idJugador, timestamp, true);
    }
}
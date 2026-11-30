/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package events;

import dtos.JugadorDTO;

/**
 * Se publica cuando ambos jugadores confirmaron. Lleva la configuración final
 * de los dos (ya con nombres por defecto y colores aleatorios resueltos).
 * colorAlternativo es distinto de null solo si ambos eligieron el mismo color:
 * cada jugador conserva el suyo y ve al oponente con ese color alternativo.
 *
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public record ConfiguracionCompletaEvent(
        JugadorDTO jugador1,
        JugadorDTO jugador2,
        String colorAlternativo,
        long timestamp,
        boolean esRemoto
) implements DomainEvent {

    public ConfiguracionCompletaEvent(JugadorDTO jugador1, JugadorDTO jugador2, String colorAlternativo) {
        this(jugador1, jugador2, colorAlternativo, System.currentTimeMillis(), false);
    }

    @Override
    public DomainEvent comoRemoto() {
        return new ConfiguracionCompletaEvent(jugador1, jugador2, colorAlternativo, timestamp, true);
    }

    /** Datos del jugador con ese id, o null si no es ninguno de los dos. */
    public JugadorDTO jugadorPorId(String id) {
        if (jugador1.id().equals(id)) return jugador1;
        if (jugador2.id().equals(id)) return jugador2;
        return null;
    }

    /** Datos del oponente de ese jugador, o null si el id no pertenece a la partida. */
    public JugadorDTO oponenteDe(String id) {
        if (jugador1.id().equals(id)) return jugador2;
        if (jugador2.id().equals(id)) return jugador1;
        return null;
    }

    /** Color con el que el jugador observador ve al oponente en su pantalla. */
    public String colorVisibleDelOponente(String idObservador) {
        if (colorAlternativo != null) {
            return colorAlternativo;
        }
        JugadorDTO oponente = oponenteDe(idObservador);
        return oponente != null ? oponente.color() : null;
    }
}
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package application.usecases;

import eventbus.IEventPublisher;
import model.aggregate.Partida;

/**
 * Caso de uso Configurar Jugador (solo se ejecuta en el Servidor, que tiene la Partida).
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public class ConfigurarJugadorUseCase {
    private final Partida partida;
    private final IEventPublisher publisher;

    public ConfigurarJugadorUseCase(Partida partida, IEventPublisher publisher) {
        this.partida = partida;
        this.publisher = publisher;
    }

    public void ejecutar(String idJugador, String nombre, String color) {
        partida.configurarJugador(idJugador, nombre, color);
        partida.extraerEventos().forEach(publisher::publicar);
    }
}
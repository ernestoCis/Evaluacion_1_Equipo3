/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import eventbus.IEventSubscriber;
import events.ConfiguracionCompletaEvent;
import events.JugadorConfiguradoEvent;
import javax.swing.SwingUtilities;

/**
 * Event handler del CU Configurar Jugador: escucha el bus y pasa los eventos
 * al controlador en el hilo de la UI (los eventos remotos llegan por el hilo del socket).
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public class ConfiguracionJugadorHandler {

    private final ConfiguracionJugadorController controller;

    public ConfiguracionJugadorHandler(ConfiguracionJugadorController controller, IEventSubscriber subscriber) {
        this.controller = controller;
        registrarSuscriptoresEventos(subscriber);
    }

    private void registrarSuscriptoresEventos(IEventSubscriber subscriber) {
        subscriber.suscribir(JugadorConfiguradoEvent.class, this::manejarJugadorConfigurado);
        subscriber.suscribir(ConfiguracionCompletaEvent.class, this::manejarConfiguracionCompleta);
    }

    public void manejarJugadorConfigurado(JugadorConfiguradoEvent evento) {
        SwingUtilities.invokeLater(() -> controller.alRecibirRivalConfirmo(evento));
    }

    public void manejarConfiguracionCompleta(ConfiguracionCompletaEvent evento) {
        SwingUtilities.invokeLater(() -> controller.alRecibirConfiguracionCompleta(evento));
    }
}
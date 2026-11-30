/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import application.IControlJuego;
import dtos.JugadorDTO;
import events.ConfiguracionCompletaEvent;
import events.JugadorConfiguradoEvent;

/**
 * Controlador (MVC) del CU Configurar Jugador: conecta la pantalla con la capa
 * de aplicación (IControlJuego) y traduce los eventos del bus a cambios del modelo.
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public class ConfiguracionJugadorController {

    private final IControlJuego control;
    private final ConfiguracionJugadorModelo modelo;

    public ConfiguracionJugadorController(IControlJuego control, ConfiguracionJugadorModelo modelo) {
        this.control = control;
        this.modelo = modelo;
    }

    /** El jugador confirmó. Nombre vacío o color nulo significan "usar el valor por defecto". */
    public void alConfirmar(String nombre, String color) {
        modelo.marcarEsperando();
        control.configurarJugador(nombre, color);
    }

    /** Llega el aviso de que alguien confirmó; solo importa si fue el rival. */
    public void alRecibirRivalConfirmo(JugadorConfiguradoEvent evento) {
        if (!evento.idJugador().equals(modelo.getJugadorLocal().id())) {
            modelo.marcarRivalConfirmo();
        }
    }

    /** Llega la configuración final: cada jugador ve al oponente con el color que le corresponde. */
    public void alRecibirConfiguracionCompleta(ConfiguracionCompletaEvent evento) {
        String idLocal = modelo.getJugadorLocal().id();
        JugadorDTO local = evento.jugadorPorId(idLocal);
        JugadorDTO rival = evento.oponenteDe(idLocal);
        if (local == null || rival == null) {
            return;
        }
        JugadorDTO oponente = new JugadorDTO(
                rival.id(), rival.nombre(), evento.colorVisibleDelOponente(idLocal), rival.puntajePartida()
        );
        modelo.actualizarConfiguracion(local, oponente);
    }
}
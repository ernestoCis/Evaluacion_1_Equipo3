/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import dtos.JugadorDTO;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Modelo (MVC) de la pantalla Configurar Jugador. Se modifica siempre desde el
 * hilo de la UI y avisa a sus observadores cada vez que cambia.
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public class ConfiguracionJugadorModelo {

    private JugadorDTO jugadorLocal;
    private JugadorDTO jugadorOponente;
    private boolean esperando;
    private boolean rivalConfirmo;
    private final List<Observador> observadores = new CopyOnWriteArrayList<>();

    public ConfiguracionJugadorModelo(JugadorDTO jugadorLocal) {
        this.jugadorLocal = jugadorLocal;
    }

    /** El jugador local ya confirmó y espera a su rival. */
    public void marcarEsperando() {
        this.esperando = true;
        notificarObservadores();
    }

    /** El rival ya confirmó su configuración (todavía no se completa la de ambos). */
    public void marcarRivalConfirmo() {
        this.rivalConfirmo = true;
        notificarObservadores();
    }

    /** Llega la configuración final de ambos: la pantalla puede terminar. */
    public void actualizarConfiguracion(JugadorDTO jugadorLocal, JugadorDTO jugadorOponente) {
        this.jugadorLocal = jugadorLocal;
        this.jugadorOponente = jugadorOponente;
        notificarObservadores();
    }

    public void suscribir(Observador o) {
        observadores.add(o);
    }

    public void notificarObservadores() {
        for (Observador o : observadores) {
            o.actualizar();
        }
    }

    public boolean isConfiguracionCompleta() { return jugadorOponente != null; }
    public boolean isEsperando() { return esperando; }
    public boolean isRivalConfirmo() { return rivalConfirmo; }
    public JugadorDTO getJugadorLocal() { return jugadorLocal; }
    public JugadorDTO getJugadorOponente() { return jugadorOponente; }
}
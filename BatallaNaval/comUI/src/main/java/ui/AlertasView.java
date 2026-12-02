/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import dtos.JugadorDTO;
import enums.MotivoFin;
import enums.ResultadoDisparo;
import eventbus.IEventSubscriber;
import events.DisparoProcesadoEvent;
import events.PartidaFinalizadaEvent;
import events.TurnoCambiadoEvent;
import java.awt.Component;
import java.awt.Window;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 *
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public class AlertasView {

    private final Component parentComponent;
    private final JugadorDTO jugadorLocal;
    private final Runnable alVolverAInicio;
    private boolean procesado = false; // Evita abrir dos veces FrameInicio

    public AlertasView(Component parentComponent, JugadorDTO jugadorLocal, IEventSubscriber subscriber) {
        this(parentComponent, jugadorLocal, subscriber, null);
    }

    public AlertasView(Component parentComponent, JugadorDTO jugadorLocal, IEventSubscriber subscriber, Runnable alVolverAInicio) {
        this.parentComponent = parentComponent;
        this.jugadorLocal = jugadorLocal;
        this.alVolverAInicio = alVolverAInicio;
        registrarSuscriptoresEventos(subscriber);
    }

    private void registrarSuscriptoresEventos(IEventSubscriber subscriber) {
        subscriber.suscribir(DisparoProcesadoEvent.class, event -> SwingUtilities.invokeLater(() -> {
            if (!event.idJugadorDisparador().equals(jugadorLocal.id())) {
                return;
            }

            if (event.resultado() == ResultadoDisparo.HUNDIDA) {
                JOptionPane.showMessageDialog(parentComponent,
                        "¡Nave enemiga completamente destruida! (+1 punto)",
                        "Alerta Impacto Nave",
                        JOptionPane.INFORMATION_MESSAGE);
            } else if (event.mensajeAviso() != null) {
                JOptionPane.showMessageDialog(parentComponent,
                        event.mensajeAviso(),
                        "Aviso de turno",
                        JOptionPane.WARNING_MESSAGE);
            }
        }));

        subscriber.suscribir(TurnoCambiadoEvent.class, event -> SwingUtilities.invokeLater(() -> {
            if (event.mensajeAviso() != null && event.idNuevoJugadorTurno().equals(jugadorLocal.id())) {
                JOptionPane.showMessageDialog(parentComponent,
                        event.mensajeAviso(),
                        "Tiempo Agotado",
                        JOptionPane.WARNING_MESSAGE);
            }
        }));

        subscriber.suscribir(PartidaFinalizadaEvent.class, event -> SwingUtilities.invokeLater(() -> {
            if (procesado) {
                return;
            }
            procesado = true;

            boolean gano = event.idGanador() != null && event.idGanador().equals(jugadorLocal.id());
            boolean porAbandono = event.motivoFin() == MotivoFin.ABANDONO;

            if (gano) {
                String mensaje = porAbandono
                        ? "¡VICTORIA!\nTu rival abandonó la partida."
                        : "¡VICTORIA!\nHundiste la última nave: la flota enemiga fue destruida por completo.";
                JOptionPane.showMessageDialog(parentComponent,
                        mensaje,
                        "Fin de Partida",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                String mensaje = porAbandono
                        ? "DERROTA.\nHas abandonado la partida."
                        : "DERROTA.\nTu flota ha sido destruida por completo.";
                JOptionPane.showMessageDialog(parentComponent,
                        mensaje,
                        "Fin de Partida",
                        JOptionPane.ERROR_MESSAGE);
            }

            if (porAbandono && alVolverAInicio != null) {
                cerrarVentanaActual();
                alVolverAInicio.run();
            }
        }));
    }

    private void cerrarVentanaActual() {
        if (parentComponent == null) {
            return;
        }
        Window ventana = (parentComponent instanceof Window)
                ? (Window) parentComponent
                : SwingUtilities.getWindowAncestor(parentComponent);
        if (ventana != null) {
            ventana.dispose();
        }
    }
}

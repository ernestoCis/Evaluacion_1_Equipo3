/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import enums.ColorNave;
import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;

/**
 * Traduce un ColorNave (que vive en la Biblioteca, sin dependencias de AWT) al
 * Color de Swing. Los valores salen del storyboard del CU Configurar Jugador.
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public final class PaletaColores {

    private static final Color GRIS = new Color(128, 128, 128);
    private static final Color TEXTO_OSCURO = new Color(30, 30, 30);
    private static final Map<ColorNave, Color> COLORES = new EnumMap<>(ColorNave.class);

    static {
        COLORES.put(ColorNave.NEGRO, new Color(0x1E1E1E));
        COLORES.put(ColorNave.BLANCO, new Color(0xF5F5F5));
        COLORES.put(ColorNave.AZUL, new Color(0x0166B8));
        COLORES.put(ColorNave.ROJO, new Color(0xEB0000));
        COLORES.put(ColorNave.MORADO, new Color(0x5807D1));
        COLORES.put(ColorNave.CAFE, new Color(0x663701));
        COLORES.put(ColorNave.AMARILLO, new Color(0xEDE900));
        COLORES.put(ColorNave.CIAN, new Color(0x00EAFF));
        COLORES.put(ColorNave.NARANJA, new Color(0xFF9500));
        COLORES.put(ColorNave.VERDE, new Color(0x258A00));
        COLORES.put(ColorNave.LIMA, new Color(0x00FF19));
        COLORES.put(ColorNave.ROSA, new Color(0xFF00E5));
    }

    private PaletaColores() {}

    public static Color colorDe(ColorNave color) {
        return color == null ? GRIS : COLORES.getOrDefault(color, GRIS);
    }

    /** Acepta el nombre del color tal como viaja en los DTO (ej. "ROJO"); gris si es nulo o desconocido. */
    public static Color colorDe(String nombre) {
        return colorDe(ColorNave.desdeNombre(nombre));
    }

    /** Blanco u oscuro, según cuál se lea mejor sobre ese fondo. */
    public static Color colorTexto(Color fondo) {
        double luminancia = 0.299 * fondo.getRed() + 0.587 * fondo.getGreen() + 0.114 * fondo.getBlue();
        return luminancia > 150 ? TEXTO_OSCURO : Color.WHITE;
    }
}
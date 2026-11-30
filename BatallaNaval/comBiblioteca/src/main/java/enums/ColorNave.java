/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package enums;

/**
 *
 * @author Jesus Cisneros, Paulina Guevara, Sebastian Villegas, Benjamin Barcelo
 */
public enum ColorNave {
    NEGRO,
    BLANCO,
    AZUL,
    ROJO,
    MORADO,
    CAFE,
    AMARILLO,
    CIAN,
    NARANJA,
    VERDE,
    LIMA,
    ROSA;

    /**
     * Convierte un texto a su color. Devuelve null si el texto es nulo, vacío
     * o no corresponde a ningún color (se interpreta como "sin color elegido").
     */
    public static ColorNave desdeNombre(String nombre) {
        if (nombre == null) {
            return null;
        }
        String limpio = nombre.trim();
        for (ColorNave c : values()) {
            if (c.name().equalsIgnoreCase(limpio)) {
                return c;
            }
        }
        return null;
    }
}
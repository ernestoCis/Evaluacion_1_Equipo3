package batallanaval.modelo;

/** «entity» Un participante de la partida. */
public class Jugador {

    private final RolJugador rol;
    private final String ip;

    public Jugador(String ip, RolJugador rol) {
        this.ip = ip;
        this.rol = rol;
    }

    public String getIp() {
        return ip;
    }

    public RolJugador getRol() {
        return rol;
    }
}

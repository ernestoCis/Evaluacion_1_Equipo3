package batallanaval.util;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;

/** Utilidad para obtener la IP de esta computadora en la red local. */
public final class Ip {

    private Ip() {
    }

    public static String obtenerIpLocal() {
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }
                for (InetAddress dir : Collections.list(ni.getInetAddresses())) {
                    if (dir instanceof Inet4Address && !dir.isLoopbackAddress()) {
                        return dir.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            // se usa la dirección de respaldo
        }
        return "127.0.0.1";
    }
}

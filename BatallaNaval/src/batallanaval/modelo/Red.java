package batallanaval.modelo;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * «component» Red: encapsula los sockets TCP.
 * El anfitrión abre un ServerSocket y el invitado abre un Socket hacia él.
 * Apenas se conecta un cliente, el servidor le responde un boolean: true si lo acepta
 * y false si ya hay rival (la partida es de 2). Cuando acepta a un rival, avisa a Conexion.
 */
public class Red {

    private static final int TIMEOUT_CONEXION_MS = 3000;

    private final int puerto;
    private final Conexion conexion;
    private ServerSocket serverSocket;
    private Socket socket;

    public Red(int puerto, Conexion conexion) {
        this.puerto = puerto;
        this.conexion = conexion;
    }

    /** Abre el servidor y deja un hilo esperando al rival. */
    public boolean abrirServidor() {
        try {
            serverSocket = new ServerSocket(puerto);
        } catch (IOException e) {
            return false;
        }
        Thread escucha = new Thread(this::esperarRival, "hilo-escucha");
        escucha.setDaemon(true);
        escucha.start();
        return true;
    }

    /** Se conecta al anfitrión. false si no existe, no responde o ya tiene rival. */
    public boolean abrirConexion(String ip) {
        Socket nuevo = new Socket();
        try {
            nuevo.connect(new InetSocketAddress(ip, puerto), TIMEOUT_CONEXION_MS);
            nuevo.setSoTimeout(TIMEOUT_CONEXION_MS);
            boolean aceptado = new DataInputStream(nuevo.getInputStream()).readBoolean();
            if (!aceptado) {
                cerrar(nuevo);
                return false;
            }
            nuevo.setSoTimeout(0);
            socket = nuevo;
            return true;
        } catch (IOException | RuntimeException e) {
            cerrar(nuevo);
            return false;
        }
    }

    /** Hilo del anfitrión: acepta a un solo rival y rechaza a los demás. */
    private void esperarRival() {
        try {
            while (!serverSocket.isClosed()) {
                Socket cliente = serverSocket.accept();

                boolean aceptado;
                synchronized (this) {
                    aceptado = socket == null || socket.isClosed();
                    if (aceptado) {
                        socket = cliente;
                    }
                }

                try {
                    DataOutputStream salida = new DataOutputStream(cliente.getOutputStream());
                    salida.writeBoolean(aceptado);
                    salida.flush();
                } catch (IOException e) {
                    aceptado = false;
                }

                if (!aceptado) {
                    synchronized (this) {
                        if (socket == cliente) {
                            socket = null;
                        }
                    }
                    cerrar(cliente);
                    continue;
                }
                conexion.rivalConectado(cliente.getInetAddress().getHostAddress());
            }
        } catch (IOException e) {
            // el servidor se cerró
        }
    }

    private static void cerrar(Socket s) {
        try {
            s.close();
        } catch (IOException e) {
            // nada que hacer
        }
    }
}

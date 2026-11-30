# Batalla Naval - Conectarse a partida

Java 17 o superior. Sin librerías externas (Swing y sockets).

## Compilar y ejecutar

```
mkdir out
javac -d out $(find src -name "*.java")
java -cp out batallanaval.Main
```

En Windows (PowerShell):

```
mkdir out
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out batallanaval.Main
```

## Probar con dos computadoras

1. Anfitrión: "Crear partida". La pantalla muestra "Esperando rival... tu IP: x.x.x.x".
2. Invitado: escribe esa IP y "Unirse a partida". El puerto es el 5000 (`Main.PUERTO`).
3. Cuando el invitado entra, las dos pantallas muestran "Partida lista".
4. Las dos deben estar en la misma red y el firewall del anfitrión debe permitir el puerto 5000.

## Estructura (MVC + Observer)

- `modelo`: Partida, Conexion, Jugador, Red (componente), IObserver, IObservable y los enums.
- `controlador`: ControlJuego (observer de Conexion).
- `vista`: PantallaConectarsePartida (observer de Partida y Conexion).
- `util`: Ip (obtiene la IP local).
- `Main`: arma el sistema y registra los observers.

## EstadoPartida: decide si todavía se puede entrar

| Estado | Significa | `agregarJugador` |
|---|---|---|
| NO_CREADA | La partida no existe todavía | Se ignora |
| CREADA | Creada y esperando rival | Agrega mientras haya cupo |
| EN_CURSO | Ya están los 2 jugadores: la partida inició | Se ignora |

Al llegar el segundo jugador la partida pasa de CREADA a EN_CURSO. Además, el servidor
(`Red`) rechaza una tercera conexión, porque solo acepta a un rival.

## Evento: quién lo emite y cuándo

| Evento | Lo emite | Cuándo |
|---|---|---|
| ESPERANDO | Conexion | El anfitrión abrió el servidor |
| JUGADOR_CONECTADO | Conexion | El invitado se conectó (o el servidor aceptó al rival) |
| JUGADOR_EN_PARTIDA | Partida | Quedó llena: pasa a EN_CURSO |
| ERROR_CONEXION | Conexion | No abrió el servidor, no encontró al anfitrión o la partida ya tenía rival |

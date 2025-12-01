// Contenido idéntico a Cliente1.java
import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Cliente2 {
    private static final String HOST = "localhost";
    private static final int PUERTO = 5000;

    public static void main(String[] args) {
        System.out.println("Cliente 2: Intentando conectar al servidor...");

        try (
                Socket socket = new Socket(HOST, PUERTO);
                PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                Scanner scanner = new Scanner(System.in)
        ) {
            System.out.println("Conectado al Servidor. Escribe 'Salir' para terminar.");

            Thread hiloEscucha = new Thread(() -> {
                try {
                    String respuestaServidor;
                    while ((respuestaServidor = entrada.readLine()) != null) {
                        System.out.println("\n[Servidor] " + respuestaServidor);
                        System.out.print("Tu mensaje: ");
                    }
                } catch (IOException e) {
                    System.out.println("\n Conexion con el servidor perdida.");
                }
            });
            hiloEscucha.start();

            String mensajeUsuario;
            while (true) {
                System.out.print("Tu mensaje: ");
                mensajeUsuario = scanner.nextLine();

                if ("Salir".equalsIgnoreCase(mensajeUsuario)) {
                    salida.println("bye");
                    break;
                }

                salida.println(mensajeUsuario);
            }

            System.out.println("Cliente 2 finalizado.");
        } catch (IOException e) {
            System.err.println("No se pudo conectar al servidor: " + e.getMessage());
        }
    }
}
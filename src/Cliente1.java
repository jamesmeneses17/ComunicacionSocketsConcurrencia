import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Cliente1 {
    private static final String HOST = "localhost";
    private static final int PUERTO = 5000;

    public static void main(String[] args) {
        System.out.println(" Cliente 1: Intentando conectar al servidor...");

        try (
                Socket socket = new Socket(HOST, PUERTO);
                PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                Scanner scanner = new Scanner(System.in)
        ) {
            System.out.println(" Conectado al Servidor. Escribe 'salir' para terminar.");

            // Hilo para escuchar respuestas del servidor de forma asíncrona
            Thread hiloEscucha = new Thread(() -> {
                try {
                    String respuestaServidor;
                    while ((respuestaServidor = entrada.readLine()) != null) {
                        System.out.println("\n[Servidor] " + respuestaServidor);
                        System.out.print("Tu mensaje: ");
                    }
                } catch (IOException e) {
                    System.out.println("\n Conexión con el servidor perdida.");
                }
            });
            hiloEscucha.start();

            // Bucle principal para enviar mensajes
            String mensajeUsuario;
            while (true) {
                System.out.print("Tu mensaje: ");
                mensajeUsuario = scanner.nextLine();

                if ("Salir".equalsIgnoreCase(mensajeUsuario)) {
                    salida.println("bye"); // Opcional, para notificar al servidor antes de salir
                    break;
                }

                salida.println(mensajeUsuario);
            }

            System.out.println(" Cliente 1 finalizado.");
        } catch (IOException e) {
            System.err.println("No se pudo conectar al servidor: " + e.getMessage());
        }
    }
}
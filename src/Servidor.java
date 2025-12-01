import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Servidor {

    private static final int PUERTO = 5000;

    // Lista para guardar todos los clientes conectados
    private static final List<ManejadorCliente> clientesActivos = Collections.synchronizedList(new ArrayList<>());

    public static void main (String[] args)  {


        ServerSocket server = null;

        try{
            server =  new ServerSocket(PUERTO);

            System.out.println("Servidor escuchand en el puerto 5000");

            // Bucle principal para aceptar conexiones continuamente
            while (true) {

                // Espera por una nueva conexión
                Socket socketCliente = server.accept();

                System.out.println("Cliente conectado");

                // manejador del cliente
                ManejadorCliente manejador = new ManejadorCliente(socketCliente);

                // Añade el nuevo cliente a la lista
                clientesActivos.add(manejador);

                // Crea y lanza el hilo para manejar a este cliente (Concurrencia)
                Thread hiloCliente = new Thread(manejador);
                hiloCliente.start();
            }

        }catch (Exception e){

            System.out.println("Error en el servidor");

        } finally {
            // Intentar cerrar el ServerSocket si se genero un error
            try {
                if (server != null) {
                    server.close();
                    System.out.println("Servidor finalizado"); // Mensaje de finalización
                }
            } catch (IOException e) {
                // Si hay un error al intentar cerrar
                System.out.println("Error al intentar cerrar el servidor.");
            }
        }
    }


    // Envía un mensaje a TODOS los clientes conectados

    public static void difundirMensaje(String mensaje, ManejadorCliente remitente) {
        // Usamos una copia de la lista para evitar problemas de concurrencia al iterar
        for (ManejadorCliente cliente : new ArrayList<>(clientesActivos)) {
            // No enviar el mensaje de vuelta al cliente que lo envio
            if (cliente != remitente) {
                cliente.enviarMensaje(mensaje);
            }
        }
    }


    // Metodo para eliminar un cliente de la lista cuando se desconecta.

    public static void eliminarCliente(ManejadorCliente cliente) {
        clientesActivos.remove(cliente);

        System.out.println("Cliente desconectado. Clientes restantes: " + clientesActivos.size());
    }
}
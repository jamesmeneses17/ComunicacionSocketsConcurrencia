import java.io.*;
import java.net.Socket;

public class ManejadorCliente implements Runnable {

    private final Socket socketCliente;
    private static final int LIMITE_MAXIMO_CARACTERES = 10;
    private PrintWriter salida;
    private BufferedReader entrada;
    private final String nombreCliente;

    public ManejadorCliente(Socket socketCliente) {
        this.socketCliente = socketCliente;
        // Identificador
        this.nombreCliente = socketCliente.getInetAddress().getHostAddress() + ":" + socketCliente.getPort();
    }

    @Override
    public void run() {
        try {
            entrada = new BufferedReader(new InputStreamReader(socketCliente.getInputStream()));
            salida = new PrintWriter(socketCliente.getOutputStream(), true);

            String mensajeEntrada;

            // Envía un mensaje de conexión a los demás clientes
            Servidor.difundirMensaje( nombreCliente + " se ha conectado.", this);

            while ((mensajeEntrada = entrada.readLine()) != null) {
                System.out.println(" Recibido de " + nombreCliente + ": " + mensajeEntrada);

                //  Validar longitud del mensaje
                if (mensajeEntrada.length() > LIMITE_MAXIMO_CARACTERES) {
                    String respuesta = " error: El mensaje excede los " + LIMITE_MAXIMO_CARACTERES + " caracteres. Por favor, ingrese una extensión adecuada.";
                    enviarMensaje(respuesta); // Respuesta directa al remitente
                    continue;
                }

                // Lógica de inversión de números
                String respuestaProcesada = procesarMensaje(mensajeEntrada);

                // Mensaje final para difundir (C1 -> C2)
                String mensajeDifusion = "[" + nombreCliente + "] dice: " + respuestaProcesada;

                // Envía el mensaje procesado de vuelta al remitente
                enviarMensaje("<- Tu mensaje procesado: " + respuestaProcesada);

                // Difunde el mensaje a TODOS los demás (C1 -> C2)
                Servidor.difundirMensaje(mensajeDifusion, this);
            }

        } catch (IOException e) {
            // El cliente se desconectó
        } finally {
            Servidor.eliminarCliente(this);
            Servidor.difundirMensaje(nombreCliente + " se ha desconectado.", this);
            try {
                if (socketCliente != null) socketCliente.close();
            } catch (IOException e) {
                System.err.println("Error al cerrar el socket: " + e.getMessage());
            }
        }
    }


     // Permite que (el servidor) envíen mensajes a este cliente

    public void enviarMensaje(String mensaje) {
        salida.println(mensaje);
    }


     //  la lógica de inversion
     private String procesarMensaje(String mensaje) {
         try {
             int numero = Integer.parseInt(mensaje);
             if (numero >= 50 && numero < 100) {


                 int digito1 = numero / 10;
                 int digito2 = numero % 10;

                 // Usamos String.format para asegurar que el resultado siempre tenga 2 dígitos
                 String invertidoStr = String.format("%d%d", digito2, digito1);

                 return " Invertido (" + mensaje + "): " + invertidoStr;
             } else {
                 return "Mensaje Aceptado: " + mensaje + " (No es invertible en el rango 50-99)";
             }
         } catch (NumberFormatException e) {
             return mensaje;
         }
     }
}
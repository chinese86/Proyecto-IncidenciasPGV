package es.pgvcanarias.sat.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class SatClient {
    private static final String HOST = "localhost";
    private static final int PORT = 5001;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado al Servidor SAT PGV Canarias (localhost:5000)");
            System.out.println("Comandos disponibles: LOGIN, ALTA, LISTAR, CLIENTES, SALIR");
            System.out.println("═══════════════════════════════════════════════════════════════");

            String linea;
            boolean autenticado = false;

            while (true) {
                System.out.print("SAT> ");
                linea = scanner.nextLine().trim();

                if (linea.equalsIgnoreCase("SALIR")) {
                    out.println("SALIR");
                    break;
                }

                out.println(linea);

                // Leer respuesta del servidor
                while ((linea = in.readLine()) != null) {
                    System.out.println(linea);
                    if (linea.contains("OK") || linea.contains("END") || linea.contains("ERROR")) {
                        break;
                    }
                }

                // Verificar autenticación para comandos ADMIN
                if (linea != null && linea.contains("LOGIN OK")) {
                    autenticado = true;
                    System.out.println("Autenticado correctamente");
                }
            }

        } catch (IOException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            System.err.println("Asegúrate de que el servidor esté corriendo en puerto 5000");
        }
    }
}

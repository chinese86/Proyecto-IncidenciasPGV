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

            String linea;
            boolean autenticado = false;
            String usuarioActual = "";
            String rolActual = "";

            mostrarMenu(autenticado, rolActual);

            while (true) {
                System.out.print("SAT> ");
                linea = scanner.nextLine().trim();

                if (linea.equalsIgnoreCase("SALIR")) {
                    out.println("SALIR");
                    break;
                }

                if(linea.equalsIgnoreCase("LOGIN")) {
                    System.out.print("Usuario: ");
                    String usuario = scanner.nextLine().trim();

                    if (usuario.isEmpty()) {
                        System.out.println("ERROR: el usuario no puede estar vacío");
                        continue;
                    }

                    System.out.print("Contraseña: ");
                    String password = scanner.nextLine().trim();

                    if (password.isEmpty()) {
                        System.out.println("Error: la contraseña no puede estar vacía");
                        continue;
                    }

                    out.println("LOGIN " + usuario + " " + password);
                    usuarioActual = usuario;
                } else if (linea.equalsIgnoreCase("ALTA")) {
                    System.out.print("Descripción de la incidencia: ");
                    String descripcion = scanner.nextLine().trim();

                    if (descripcion.isEmpty()) {
                        System.out.println("Error: debe introducir una descripción");
                        continue;
                    }

                    out.println("ALTA " + descripcion);
                } else if (linea.equalsIgnoreCase("CERRAR")) {
                    System.out.print("ID de la incidencia a cerrar: ");
                    String idStr = scanner.nextLine().trim();

                    if (idStr.isEmpty()) {
                        System.out.println("Error: debe introducir un ID");
                        continue;
                    }

                    try {
                        Long.parseLong(idStr); // Validar que sea un número
                        out.println("CERRAR " + idStr);
                    } catch (NumberFormatException e) {
                        System.out.println("Error: el ID debe ser un número válido");
                        continue;
                    }
                } else {
                    out.println(linea);
                }


                // Leer respuesta del servidor
                while ((linea = in.readLine()) != null) {
                    // Verificar autenticación para comandos ADMIN
                    if (linea.contains("LOGIN OK - Rol:")) {
                        autenticado = true;
                        rolActual = linea.substring(linea.indexOf("Rol: ") + 5).trim();
                        System.out.println(linea);
                        System.out.println("Autenticado correctamente como: " + usuarioActual + " (" + rolActual + ")");
                        mostrarMenu(autenticado, rolActual);
                    }
                    // Ocultar líneas técnicas (OK con número y END)
                    else if (linea.matches("OK \\d+") || linea.equals("END")) {
                        // No mostrar estas líneas técnicas
                    } else {
                        // Mostrar el resto de líneas
                        System.out.println(linea);
                    }

                    // Terminar lectura cuando recibimos END (comandos con múltiples líneas)
                    // o cuando recibimos una línea con OK/ERROR (comandos de una sola línea)
                    if (linea.contains("END")) {
                        break;
                    }
                    if (linea.contains("ERROR")) {
                        break;
                    }
                    if (linea.startsWith("OK") && !linea.matches("OK \\d+")) {
                        // OK seguido de mensaje (no OK + número como en LISTAR)
                        break;
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            System.err.println("Asegúrate de que el servidor esté corriendo en puerto 5000");
        }
    }

    // Método para mostrar el menú de comandos disponibles según el estado de autenticación y rol del usuario
    private static void mostrarMenu(boolean autenticado, String rolActual) {
        System.out.println("═══════════════════════════════════════════════════════════════");
        if(!autenticado) {
            System.out.println("Comandos disponibles: LOGIN, SALIR");
        } else {
            System.out.print("Comandos disponibles: LISTAR, ALTA, CERRAR");
            if ("ADMIN".equals(rolActual)) {
                System.out.print(", CLIENTES");
            }
            System.out.println(", SALIR");
        }
        System.out.println("═══════════════════════════════════════════════════════════════");
    }
}

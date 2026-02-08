package es.pgvcanarias.sat.server;

import es.pgvcanarias.sat.common.Role;
import es.pgvcanarias.sat.model.User;
import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private final Map<String, UserCredentials> users = new HashMap<>();

    public AuthService() {
        // Inicializar usuarios del sistema
        users.put("admin", new UserCredentials("admin123", Role.ADMIN));
        users.put("admin2", new UserCredentials("admin456", Role.ADMIN));
        users.put("usuario1", new UserCredentials("pass123", Role.USER));
        users.put("usuario2", new UserCredentials("pass456", Role.USER));
        users.put("tecnico", new UserCredentials("tecnico123", Role.USER));
    }

    public User login(String username, String password) {
        System.out.println("LOGIN INTENTADO: '" + username + "' / '" + password + "'");

        UserCredentials credentials = users.get(username.trim());
        if (credentials != null && credentials.password.equals(password.trim())) {
            System.out.println("CREDENCIALES CORRECTAS → " + credentials.role);
            return new User(username.trim(), credentials.role);
        }

        System.out.println("CREDENCIALES FALLIDAS");
        return null;
    }

    // Clase interna para almacenar credenciales
    private static class UserCredentials {
        final String password;
        final Role role;

        UserCredentials(String password, Role role) {
            this.password = password;
            this.role = role;
        }
    }
}

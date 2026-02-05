package es.pgvcanarias.sat.server;

import es.pgvcanarias.sat.common.Role;
import es.pgvcanarias.sat.model.User;

import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private final Map<String, User> users = new HashMap<>();

    public AuthService() {
        // Usuarios simulados (cambia contraseñas si quieres)
        users.put("admin", new User("admin", Role.ADMIN));
        users.put("usuario1", new User("usuario1", Role.USER));
        users.put("usuario2", new User("usuario2", Role.USER));
    }

    public User authenticate(String username, String password) {
        User user = users.get(username);
        // Contraseña simple: username + "123"
        if (user != null && (username + "123").equals(password)) {
            return user;
        }
        return null;
    }
}

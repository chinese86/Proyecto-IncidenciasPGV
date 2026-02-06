package es.pgvcanarias.sat.server;

import es.pgvcanarias.sat.common.Role;
import es.pgvcanarias.sat.model.User;

public class AuthService {
    public User login(String username, String password) {
        System.out.println("LOGIN INTENTADO: '" + username + "' / '" + password + "'");

        if ("admin".equals(username.trim()) && "admin123".equals(password.trim())) {
            System.out.println("CREDENCIALES CORRECTAS → ADMIN");
            return new User(username.trim(), Role.ADMIN);
        }

        System.out.println("CREDENCIALES FALLIDAS");
        return null;
    }
}

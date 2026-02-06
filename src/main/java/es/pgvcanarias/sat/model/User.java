package es.pgvcanarias.sat.model;

import es.pgvcanarias.sat.common.Role;

public class User {
    private String username;
    private Role role;

    public User(String username, Role role) {
        this.username = (username != null) ? username : "unknown";
        this.role = (role != null) ? role : Role.USER;
    }


    public String getUsername() { return username; }
    public Role getRole() { return role; }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}

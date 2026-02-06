package es.pgvcanarias.sat.server;

import es.pgvcanarias.sat.model.User;
import java.net.Socket;

public class ClientInfo {
    private final Socket socket;
    private User user;

    public ClientInfo(Socket socket) {
        this.socket = socket;
    }

    public void setUser(User user) { this.user = user; }
    public User getUser() { return user; }

    @Override
    public String toString() {
        String name = (user != null ? user.getUsername() + " (" + user.getRole() + ")" : "ANÓNIMO");
        return name + " " + socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
    }
}

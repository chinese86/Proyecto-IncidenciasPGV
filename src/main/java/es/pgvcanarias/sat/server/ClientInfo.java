package es.pgvcanarias.sat.server;

import es.pgvcanarias.sat.common.Role;
import es.pgvcanarias.sat.model.User;

public class ClientInfo {
    public final String remoteAddress;
    public final int remotePort;
    public User user;
    public Role role;

    public ClientInfo(String addr, int port) {
        this.remoteAddress = addr;
        this.remotePort = port;
    }

    @Override
    public String toString() {
        return (user != null ? user.getUsername() + " " : "") +
                remoteAddress + ":" + remotePort;
    }
}

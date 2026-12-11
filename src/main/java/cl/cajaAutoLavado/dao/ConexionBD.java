package cl.cajaAutoLavado.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private final String url;
    private final String usuario;
    private final String password;

    public ConexionBD() {
        this("jdbc:mysql://localhost:3307/cajaautolavado", "cajaautolavado", "CajaAutolavado2026");
    }

    public ConexionBD(String url, String usuario, String password) {
        this.url = url;
        this.usuario = usuario;
        this.password = password;
    }

    public Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }
}

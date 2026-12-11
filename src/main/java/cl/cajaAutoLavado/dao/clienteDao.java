package cl.cajaAutoLavado.dao;

import cl.cajaAutoLavado.models.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class clienteDao {
    private static final String INSERTAR_CLIENTE =
        "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";
    private static final String BUSCAR_CLIENTE =
        "SELECT rut, nombre, telefono FROM cliente WHERE rut=?";

    private final ConexionBD conexionBD;

    public clienteDao() {
        this(new ConexionBD());
    }

    public clienteDao(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    public Cliente guardarCliente(Cliente cliente) throws SQLException {
        validarCliente(cliente);

        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(INSERTAR_CLIENTE)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, telefonoOpcional(cliente.getTelefono()));
            ps.executeUpdate();
        }
        return cliente;
    }

    public Optional<Cliente> buscarCliente(String rut) throws SQLException {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(BUSCAR_CLIENTE)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearCliente(rs)) : Optional.empty();
            }
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
            rs.getString("rut"),
            rs.getString("nombre"),
            rs.getString("telefono")
        );
    }

    private void validarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente requerido");
        }
        validarCampo(cliente.getRut(), 12, "RUT");
        validarCampo(cliente.getNombre(), 50, "Nombre");
        if (cliente.getTelefono() != null && cliente.getTelefono().length() > 15) {
            throw new IllegalArgumentException(
                "Teléfono debe tener máximo 15 caracteres"
            );
        }
    }

    private void validarCampo(String valor, int longitudMaxima, String nombreCampo) {
        if (valor == null || valor.isBlank() || valor.length() > longitudMaxima) {
            throw new IllegalArgumentException(
                nombreCampo + " es obligatorio y debe tener máximo "
                    + longitudMaxima + " caracteres"
            );
        }
    }

    private String telefonoOpcional(String telefono) {
        return telefono == null || telefono.isBlank() ? null : telefono.trim();
    }
}

package cl.cajaAutoLavado.dao;

import cl.cajaAutoLavado.models.Cliente;
import cl.cajaAutoLavado.models.Lavado;
import cl.cajaAutoLavado.models.LavadoBasico;
import cl.cajaAutoLavado.models.LavadoMedio;
import cl.cajaAutoLavado.models.LavadoPremium;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LavadoDao {

    // ==================== CREATE ====================
    private static final String INSERTAR_LAVADO =
        "INSERT INTO lavado (rut_cliente, patente, tipo_vehiculo, fecha_ingreso) VALUES (?, ?, ?, ?)";

    private static final String INSERTAR_BASICO =
        "INSERT INTO basico (id_lavado, tipo_lavado, pasadas_agua, incluye_aspirado, costo, precio_final) "
        + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String INSERTAR_MEDIO =
        "INSERT INTO medio (id_lavado, tipo_lavado, pasadas_agua, incluye_aspirado, tipo_cera, cantidad_alfombras, costo, precio_final) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String INSERTAR_PREMIUM =
        "INSERT INTO premium (id_lavado, tipo_lavado, pasadas_agua, incluye_aspirado, tipo_cera, cantidad_alfombras, nivel_pulido, incluye_lavado_motor, costo, precio_final) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    // ==================== READ / LISTAR ====================
    private static final String LISTAR_LAVADOS =
        "SELECT l.id, l.rut_cliente, c.nombre AS nombre_cliente, l.patente, "
        + "l.tipo_vehiculo, l.fecha_ingreso "
        + "FROM lavado l JOIN cliente c ON c.rut=l.rut_cliente";

    private static final String BUSCAR_LAVADO =
        "SELECT l.id, l.rut_cliente, c.nombre AS nombre_cliente, l.patente, "
        + "l.tipo_vehiculo, l.fecha_ingreso "
        + "FROM lavado l JOIN cliente c ON c.rut=l.rut_cliente WHERE l.id = ?";

    private static final String LISTAR_BASICO =
        "SELECT id_basico, id_lavado, tipo_lavado, pasadas_agua, incluye_aspirado, costo, precio_final "
        + "FROM basico WHERE id_lavado = ?";

    private static final String LISTAR_MEDIO =
        "SELECT id_medio, id_lavado, tipo_lavado, pasadas_agua, incluye_aspirado, tipo_cera, cantidad_alfombras, costo, precio_final "
        + "FROM medio WHERE id_lavado = ?";

    private static final String LISTAR_PREMIUM =
        "SELECT id_premium, id_lavado, tipo_lavado, pasadas_agua, incluye_aspirado, tipo_cera, cantidad_alfombras, nivel_pulido, incluye_lavado_motor, costo, precio_final "
        + "FROM premium WHERE id_lavado = ?";

    // ==================== UPDATE ====================
    private static final String ACTUALIZAR_LAVADO =
        "UPDATE lavado SET rut_cliente = ?, patente = ?, tipo_vehiculo = ?, fecha_ingreso = ? WHERE id = ?";

    private static final String ACTUALIZAR_BASICO =
        "UPDATE basico SET tipo_lavado = ?, pasadas_agua = ?, incluye_aspirado = ?, "
        + "costo = ?, precio_final = ? WHERE id_lavado = ?";

    private static final String ACTUALIZAR_MEDIO =
        "UPDATE medio SET tipo_lavado = ?, pasadas_agua = ?, incluye_aspirado = ?, "
        + "tipo_cera = ?, cantidad_alfombras = ?, costo = ?, precio_final = ? WHERE id_lavado = ?";

    private static final String ACTUALIZAR_PREMIUM =
        "UPDATE premium SET tipo_lavado = ?, pasadas_agua = ?, incluye_aspirado = ?, "
        + "tipo_cera = ?, cantidad_alfombras = ?, nivel_pulido = ?, incluye_lavado_motor = ?, "
        + "costo = ?, precio_final = ? WHERE id_lavado = ?";

    // ==================== DELETE ====================
    private static final String ELIMINAR_BASICO =
        "DELETE FROM basico WHERE id_lavado = ?";

    private static final String ELIMINAR_MEDIO =
        "DELETE FROM medio WHERE id_lavado = ?";

    private static final String ELIMINAR_PREMIUM =
        "DELETE FROM premium WHERE id_lavado = ?";

    private static final String ELIMINAR_LAVADO =
        "DELETE FROM lavado WHERE id = ?";

    
    private final ConexionBD conexionBD;

    public LavadoDao() {
        this(new ConexionBD());
    }

    public LavadoDao(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }


    public Lavado guardarLavado(Lavado lavado) throws SQLException {
        validarLavado(lavado);

        try (Connection con = conexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                int idLavado = insertarLavado(con, lavado);
                insertarDetalle(con, idLavado, lavado);
                con.commit();
                return buscarLavado(idLavado).orElse(lavado);
            } catch (SQLException | RuntimeException error) {
                con.rollback();
                throw error;
            }
        }
    }

    public Lavado guardarLavado(Lavado lavado, Cliente cliente) throws SQLException {
        if (lavado == null || cliente == null) {
            throw new IllegalArgumentException("Lavado y cliente son requeridos");
        }
        lavado.setClienteRut(cliente.getRut());
        return guardarLavado(lavado);
    }

    public Lavado actualizarLavado(int idLavado, Lavado lavado) throws SQLException {
        validarLavado(lavado);

        try (Connection con = conexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(ACTUALIZAR_LAVADO)) {
                    ps.setString(1, lavado.getClienteRut());
                    ps.setString(2, lavado.getPatente());
                    ps.setString(3, lavado.getTipoVehiculo());
                    ps.setDate(4, Date.valueOf(lavado.getFechaIngreso()));
                    ps.setInt(5, idLavado);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se encontró el lavado.");
                    }
                }

                actualizarDetalle(con, idLavado, lavado);
                con.commit();
                return buscarLavado(idLavado).orElse(lavado);
            } catch (SQLException | RuntimeException error) {
                con.rollback();
                throw error;
            }
        }
    }

    public Optional<Lavado> buscarLavado(int idLavado) throws SQLException {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(BUSCAR_LAVADO)) {
            ps.setInt(1, idLavado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearLavado(con, rs)) : Optional.empty();
            }
        }
    }

    public List<Lavado> listarLavados() throws SQLException {
        List<Lavado> lavados = new ArrayList<>();
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(LISTAR_LAVADOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lavados.add(mapearLavado(con, rs));
            }
        }
        return lavados;
    }

    public void eliminarLavado(int idLavado) throws SQLException {
        try (Connection con = conexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                eliminarDetalle(con, idLavado);
                try (PreparedStatement ps = con.prepareStatement(ELIMINAR_LAVADO)) {
                    ps.setInt(1, idLavado);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se encontró el lavado.");
                    }
                }
                con.commit();
            } catch (SQLException | RuntimeException error) {
                con.rollback();
                throw error;
            }
        }
    }

    private int insertarLavado(Connection con, Lavado lavado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
            INSERTAR_LAVADO,
            Statement.RETURN_GENERATED_KEYS
        )) {
            ps.setString(1, lavado.getClienteRut());
            ps.setString(2, lavado.getPatente());
            ps.setString(3, lavado.getTipoVehiculo());
            ps.setDate(4, Date.valueOf(lavado.getFechaIngreso()));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el id del lavado.");
            }
        }
    }

    private void insertarDetalle(
        Connection con,
        int idLavado,
        Lavado lavado
    ) throws SQLException {
        if (lavado instanceof LavadoBasico basico) {
            try (PreparedStatement ps = con.prepareStatement(INSERTAR_BASICO)) {
                ps.setInt(1, idLavado);
                ps.setString(2, lavado.getTipoLavado());
                ps.setInt(3, basico.getPasadasAgua());
                ps.setBoolean(4, basico.isIncluyeAspirado());
                ps.setInt(5, lavado.calcularCostoLavado());
                ps.setInt(6, lavado.calcularPrecioFinal());
                ps.executeUpdate();
            }
        } else if (lavado instanceof LavadoMedio medio) {
            try (PreparedStatement ps = con.prepareStatement(INSERTAR_MEDIO)) {
                ps.setInt(1, idLavado);
                ps.setString(2, lavado.getTipoLavado());
                ps.setInt(3, medio.getPasadasAguaIncluidas());
                ps.setBoolean(4, medio.isIncluyeAspirado());
                ps.setString(5, medio.getTipoCera());
                ps.setInt(6, medio.getCantidadAlfombras());
                ps.setInt(7, lavado.calcularCostoLavado());
                ps.setInt(8, lavado.calcularPrecioFinal());
                ps.executeUpdate();
            }
        } else if (lavado instanceof LavadoPremium premium) {
            try (PreparedStatement ps = con.prepareStatement(INSERTAR_PREMIUM)) {
                ps.setInt(1, idLavado);
                ps.setString(2, lavado.getTipoLavado());
                ps.setInt(3, premium.getPasadasAguaIncluidas());
                ps.setBoolean(4, premium.isIncluyeAspirado());
                ps.setString(5, premium.getTipoCeraIncluida());
                ps.setInt(6, premium.getCantidadAlfombrasIncluidas());
                ps.setInt(7, premium.getNivelPulido());
                ps.setBoolean(8, premium.isIncluyeLavadoMotor());
                ps.setInt(9, lavado.calcularCostoLavado());
                ps.setInt(10, lavado.calcularPrecioFinal());
                ps.executeUpdate();
            }
        } else {
            throw new SQLException("Tipo de lavado desconocido");
        }
    }

    private void eliminarDetalle(Connection con, int idLavado) throws SQLException {
        ejecutarEliminacion(con, ELIMINAR_BASICO, idLavado);
        ejecutarEliminacion(con, ELIMINAR_MEDIO, idLavado);
        ejecutarEliminacion(con, ELIMINAR_PREMIUM, idLavado);
    }

    private void actualizarDetalle(
        Connection con,
        int idLavado,
        Lavado lavado
    ) throws SQLException {
        if (lavado instanceof LavadoBasico basico) {
            ejecutarEliminacion(con, ELIMINAR_MEDIO, idLavado);
            ejecutarEliminacion(con, ELIMINAR_PREMIUM, idLavado);
            try (PreparedStatement ps = con.prepareStatement(ACTUALIZAR_BASICO)) {
                ps.setString(1, lavado.getTipoLavado());
                ps.setInt(2, basico.getPasadasAgua());
                ps.setBoolean(3, basico.isIncluyeAspirado());
                ps.setInt(4, lavado.calcularCostoLavado());
                ps.setInt(5, lavado.calcularPrecioFinal());
                ps.setInt(6, idLavado);
                if (ps.executeUpdate() == 0) {
                    insertarDetalle(con, idLavado, lavado);
                }
            }
        } else if (lavado instanceof LavadoMedio medio) {
            ejecutarEliminacion(con, ELIMINAR_BASICO, idLavado);
            ejecutarEliminacion(con, ELIMINAR_PREMIUM, idLavado);
            try (PreparedStatement ps = con.prepareStatement(ACTUALIZAR_MEDIO)) {
                ps.setString(1, lavado.getTipoLavado());
                ps.setInt(2, medio.getPasadasAguaIncluidas());
                ps.setBoolean(3, medio.isIncluyeAspirado());
                ps.setString(4, medio.getTipoCera());
                ps.setInt(5, medio.getCantidadAlfombras());
                ps.setInt(6, lavado.calcularCostoLavado());
                ps.setInt(7, lavado.calcularPrecioFinal());
                ps.setInt(8, idLavado);
                if (ps.executeUpdate() == 0) {
                    insertarDetalle(con, idLavado, lavado);
                }
            }
        } else if (lavado instanceof LavadoPremium premium) {
            ejecutarEliminacion(con, ELIMINAR_BASICO, idLavado);
            ejecutarEliminacion(con, ELIMINAR_MEDIO, idLavado);
            try (PreparedStatement ps = con.prepareStatement(ACTUALIZAR_PREMIUM)) {
                ps.setString(1, lavado.getTipoLavado());
                ps.setInt(2, premium.getPasadasAguaIncluidas());
                ps.setBoolean(3, premium.isIncluyeAspirado());
                ps.setString(4, premium.getTipoCeraIncluida());
                ps.setInt(5, premium.getCantidadAlfombrasIncluidas());
                ps.setInt(6, premium.getNivelPulido());
                ps.setBoolean(7, premium.isIncluyeLavadoMotor());
                ps.setInt(8, lavado.calcularCostoLavado());
                ps.setInt(9, lavado.calcularPrecioFinal());
                ps.setInt(10, idLavado);
                if (ps.executeUpdate() == 0) {
                    insertarDetalle(con, idLavado, lavado);
                }
            }
        } else {
            throw new SQLException("Tipo de lavado desconocido");
        }
    }

    private void ejecutarEliminacion(
        Connection con,
        String sql,
        int idLavado
    ) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLavado);
            ps.executeUpdate();
        }
    }

    private Lavado mapearLavado(Connection con, ResultSet rs) throws SQLException {
        int idLavado = rs.getInt("id");
        String codigo = String.format("LAV-%04d", idLavado);
        String rutCliente = rs.getString("rut_cliente");
        String patente = rs.getString("patente");
        String tipoVehiculo = rs.getString("tipo_vehiculo");
        java.time.LocalDate fecha = rs.getDate("fecha_ingreso").toLocalDate();

        Lavado lavado = buscarDetalle(con, LISTAR_PREMIUM, idLavado, codigo,
            patente, tipoVehiculo, fecha, rutCliente);
        if (lavado == null) {
            lavado = buscarDetalle(con, LISTAR_MEDIO, idLavado, codigo,
                patente, tipoVehiculo, fecha, rutCliente);
        }
        if (lavado == null) {
            lavado = buscarDetalle(con, LISTAR_BASICO, idLavado, codigo,
                patente, tipoVehiculo, fecha, rutCliente);
        }
        if (lavado != null) {
            lavado.setNombreCliente(rs.getString("nombre_cliente"));
        }
        return lavado;
    }

    private Lavado buscarDetalle(
        Connection con,
        String sql,
        int idLavado,
        String codigo,
        String patente,
        String tipoVehiculo,
        java.time.LocalDate fecha,
        String rutCliente
    ) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLavado);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                Lavado lavado;
                if (sql.equals(LISTAR_BASICO)) {
                    lavado = new LavadoBasico(
                        codigo, patente, tipoVehiculo, fecha, rutCliente,
                        rs.getInt("pasadas_agua"),
                        rs.getBoolean("incluye_aspirado")
                    );
                } else if (sql.equals(LISTAR_MEDIO)) {
                    lavado = new LavadoMedio(
                        codigo, patente, tipoVehiculo, fecha, rutCliente,
                        rs.getInt("pasadas_agua"),
                        rs.getBoolean("incluye_aspirado"),
                        rs.getString("tipo_cera"),
                        rs.getInt("cantidad_alfombras")
                    );
                } else {
                    lavado = new LavadoPremium(
                        codigo, patente, tipoVehiculo, fecha, rutCliente,
                        rs.getInt("pasadas_agua"),
                        rs.getBoolean("incluye_aspirado"),
                        rs.getString("tipo_cera"),
                        rs.getInt("cantidad_alfombras"),
                        rs.getInt("nivel_pulido"),
                        rs.getBoolean("incluye_lavado_motor")
                    );
                }
                return lavado;
            }
        }
    }

    private void validarLavado(Lavado lavado) {
        if (lavado == null) {
            throw new IllegalArgumentException("Lavado requerido");
        }
        if (lavado.getClienteRut() == null || lavado.getClienteRut().isBlank()) {
            throw new IllegalArgumentException("RUT del cliente requerido");
        }
        if (!Lavado.patenteValida(lavado.getPatente())) {
            throw new IllegalArgumentException("Patente inválida");
        }
        if (lavado.getTipoVehiculo() == null || lavado.getTipoVehiculo().isBlank()) {
            throw new IllegalArgumentException("Tipo de vehículo requerido");
        }
        if (lavado.getFechaIngreso() == null) {
            throw new IllegalArgumentException("Fecha de ingreso requerida");
        }
    }
}
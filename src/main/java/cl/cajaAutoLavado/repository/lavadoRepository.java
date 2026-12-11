package cl.cajaAutoLavado.repository;

import cl.cajaAutoLavado.dao.LavadoDao;
import cl.cajaAutoLavado.models.Cliente;
import cl.cajaAutoLavado.models.Lavado;

import java.sql.SQLException;
import java.util.List;

public class lavadoRepository {
    private final LavadoDao lavadoDao;

    public lavadoRepository() {
        this(new LavadoDao());
    }

    public lavadoRepository(LavadoDao lavadoDao) {
        this.lavadoDao = lavadoDao;
    }

    public Lavado guardarLavado(Lavado lavado, Cliente cliente) throws SQLException {
        return lavadoDao.guardarLavado(lavado, cliente);
    }

    public Lavado actualizarLavado(int idLavado, Lavado lavado) throws SQLException {
        return lavadoDao.actualizarLavado(idLavado, lavado);
    }

    public List<Lavado> listarLavados() throws SQLException {
        return lavadoDao.listarLavados();
    }

    public void eliminarLavado(int idLavado) throws SQLException {
        lavadoDao.eliminarLavado(idLavado);
    }
}

package cl.cajaAutoLavado.repository;

import cl.cajaAutoLavado.dao.clienteDao;
import cl.cajaAutoLavado.models.Cliente;

import java.sql.SQLException;
import java.util.Optional;

public class clienteRepository {
    private final clienteDao clienteDao;

    public clienteRepository() {
        this(new clienteDao());
    }

    public clienteRepository(clienteDao clienteDao) {
        this.clienteDao = clienteDao;
    }

    public Cliente guardarCliente(Cliente cliente) throws SQLException {
        return clienteDao.guardarCliente(cliente);
    }

    public Optional<Cliente> buscarCliente(String rut) throws SQLException {
        return clienteDao.buscarCliente(rut);
    }
}

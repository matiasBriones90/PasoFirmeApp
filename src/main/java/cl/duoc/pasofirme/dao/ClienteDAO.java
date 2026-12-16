package cl.duoc.pasofirme.dao;

import cl.duoc.pasofirme.model.Cliente;

import java.util.List;

public interface ClienteDAO {
    List<Cliente> listar() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;
}

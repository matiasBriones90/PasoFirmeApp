package cl.duoc.pasofirme.dao;

import cl.duoc.pasofirme.model.Cliente;
import cl.duoc.pasofirme.model.EstadoPedido;
import cl.duoc.pasofirme.model.Zapatilla;

import java.util.List;
import java.util.Map;

public interface ZapatillaDAO {
    List<Zapatilla> listar(Map<Integer, Cliente> clientesPorId) throws PersistenciaException;

    void insertar(Zapatilla zapatilla) throws PersistenciaException;

    void actualizar(Zapatilla zapatilla) throws PersistenciaException;

    void actualizarEstado(String codigo, EstadoPedido estado) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;
}

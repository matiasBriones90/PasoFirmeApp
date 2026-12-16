package cl.duoc.pasofirme.dao;

import cl.duoc.pasofirme.conexion.ConexionBD;
import cl.duoc.pasofirme.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOSQLite implements ClienteDAO {
    private static final String SQL_LISTAR =
            "SELECT id_cliente, rut, nombre, telefono FROM cliente ORDER BY nombre";
    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Cliente> listar() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")));
            }
            return clientes;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los clientes: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar al cliente " + cliente.getRut() + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar al cliente: " + e.getMessage(), e);
        }
    }
}

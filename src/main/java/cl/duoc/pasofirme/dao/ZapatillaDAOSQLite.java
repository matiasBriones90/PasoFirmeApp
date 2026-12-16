package cl.duoc.pasofirme.dao;

import cl.duoc.pasofirme.conexion.ConexionBD;
import cl.duoc.pasofirme.model.Cliente;
import cl.duoc.pasofirme.model.EstadoPedido;
import cl.duoc.pasofirme.model.Zapatilla;
import cl.duoc.pasofirme.model.ZapatillaDeportiva;
import cl.duoc.pasofirme.model.ZapatillaNormal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ZapatillaDAOSQLite implements ZapatillaDAO {
    private static final int ID_TIPO_NORMAL = 1;
    private static final int ID_TIPO_DEPORTIVA = 2;

    private static final String SQL_LISTAR =
            "SELECT codigo, id_tipo, id_estado, id_cliente, marca, modelo, talla, precio_base, imagen "
            + "FROM zapatilla ORDER BY codigo";
    private static final String SQL_INSERTAR =
            "INSERT INTO zapatilla (codigo, id_tipo, id_estado, id_cliente, marca, modelo, talla, precio_base, imagen) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE zapatilla SET id_cliente = ?, marca = ?, modelo = ?, talla = ?, precio_base = ?, imagen = ? "
            + "WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_ESTADO =
            "UPDATE zapatilla SET id_estado = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM zapatilla WHERE codigo = ?";
    private static final String SQL_EXISTE =
            "SELECT 1 FROM zapatilla WHERE codigo = ?";

    @Override
    public List<Zapatilla> listar(Map<Integer, Cliente> clientesPorId) throws PersistenciaException {
        List<Zapatilla> zapatillas = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                zapatillas.add(crearDesdeFila(rs, clientesPorId));
            }
            return zapatillas;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer las zapatillas: " + e.getMessage(), e);
        }
    }

    private Zapatilla crearDesdeFila(ResultSet rs, Map<Integer, Cliente> clientesPorId) throws SQLException {
        Cliente cliente = clientesPorId.get(rs.getInt("id_cliente"));
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int talla = rs.getInt("talla");
        int precioBase = rs.getInt("precio_base");

        Zapatilla zapatilla;
        if (rs.getInt("id_tipo") == ID_TIPO_NORMAL) {
            zapatilla = new ZapatillaNormal(codigo, marca, modelo, talla, precioBase, cliente);
        } else {
            zapatilla = new ZapatillaDeportiva(codigo, marca, modelo, talla, precioBase, cliente);
        }
        zapatilla.setEstado(EstadoPedido.desdeOrden(rs.getInt("id_estado")));
        zapatilla.setImagen(rs.getBytes("imagen"));
        return zapatilla;
    }

    @Override
    public void insertar(Zapatilla zapatilla) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, zapatilla.getCodigo());
            ps.setInt(2, idTipo(zapatilla));
            ps.setInt(3, zapatilla.getEstado().getOrden());
            ps.setInt(4, zapatilla.getCliente().getId());
            ps.setString(5, zapatilla.getMarca());
            ps.setString(6, zapatilla.getModelo());
            ps.setInt(7, zapatilla.getTalla());
            ps.setInt(8, zapatilla.getPrecioBase());
            ps.setBytes(9, zapatilla.getImagen());
            verificarUnaFila(ps.executeUpdate(), "registrar", zapatilla.getCodigo());
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la zapatilla: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Zapatilla zapatilla) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setInt(1, zapatilla.getCliente().getId());
            ps.setString(2, zapatilla.getMarca());
            ps.setString(3, zapatilla.getModelo());
            ps.setInt(4, zapatilla.getTalla());
            ps.setInt(5, zapatilla.getPrecioBase());
            ps.setBytes(6, zapatilla.getImagen());
            ps.setString(7, zapatilla.getCodigo());
            verificarUnaFila(ps.executeUpdate(), "actualizar", zapatilla.getCodigo());
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la zapatilla: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarEstado(String codigo, EstadoPedido estado) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setInt(1, estado.getOrden());
            ps.setString(2, codigo);
            verificarUnaFila(ps.executeUpdate(), "cambiar el estado de", codigo);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            verificarUnaFila(ps.executeUpdate(), "eliminar", codigo);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la zapatilla: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo revisar el código: " + e.getMessage(), e);
        }
    }

    private int idTipo(Zapatilla zapatilla) {
        return zapatilla instanceof ZapatillaNormal ? ID_TIPO_NORMAL : ID_TIPO_DEPORTIVA;
    }

    private void verificarUnaFila(int filas, String accion, String codigo) throws PersistenciaException {
        if (filas != 1) {
            throw new PersistenciaException("No se pudo " + accion + " la zapatilla " + codigo
                    + ": la base de datos no encontró el registro.");
        }
    }
}

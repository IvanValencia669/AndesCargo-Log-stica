package com.example.andescargologistica.dao;

import com.example.andescargologistica.conexion.ConexionBD;
import com.example.andescargologistica.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    private static final String SQL_INSERT =
            "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE cliente SET rut = ?, nombre_completo = ?, telefono = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM cliente WHERE id = ?";
    private static final String SQL_SELECT_BY_ID =
            "SELECT id, rut, nombre_completo, telefono FROM cliente WHERE id = ?";
    private static final String SQL_SELECT_BY_RUT =
            "SELECT id, rut, nombre_completo, telefono FROM cliente WHERE rut = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id, rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo ASC";

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            throw new PersistenciaException("El cliente no puede ser nulo.");
        }

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el cliente en la base de datos.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new PersistenciaException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("Error al insertar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        if (cliente == null || cliente.getId() <= 0) {
            throw new PersistenciaException("El cliente debe tener un identificador válido para actualizar.");
        }

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setInt(4, cliente.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró un cliente con el ID " + cliente.getId() + ".");
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new PersistenciaException("Ya existe otro cliente registrado con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("Error al actualizar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró un cliente con el ID " + id + ".");
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new PersistenciaException("No se puede eliminar el cliente porque tiene despachos asociados.", e);
            }
            throw new PersistenciaException("Error al eliminar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Cliente buscarPorId(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearCliente(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar cliente por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            return null;
        }
        String rutNormalizado = rut.trim().toUpperCase();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_RUT)) {

            ps.setString(1, rutNormalizado);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearCliente(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar cliente por RUT: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
            return clientes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes: " + e.getMessage(), e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
        cliente.setId(rs.getInt("id"));
        return cliente;
    }
}
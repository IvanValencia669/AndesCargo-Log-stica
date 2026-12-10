package com.example.andescargologistica.dao;

import com.example.andescargologistica.conexion.ConexionBD;
import com.example.andescargologistica.model.Cliente;
import com.example.andescargologistica.model.Despacho;
import com.example.andescargologistica.model.DespachoExpres;
import com.example.andescargologistica.model.DespachoRefrigerado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DespachoDAOImpl implements DespachoDAO {

    public static final int TIPO_EXPRES = 1;
    public static final int TIPO_REFRIGERADO = 2;

    private static final String SQL_INSERT = """
            INSERT INTO despacho (
                codigo, id_tipo, id_cliente, descripcion_carga, ciudad_destino,
                peso_kg, estado, plazo_max_horas, seguro_carga_fragil,
                temperatura_requerida, monitoreo_termico_activo
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_SELECT_ALL = """
            SELECT d.id, d.codigo, d.id_tipo, d.id_cliente, d.descripcion_carga,
                   d.ciudad_destino, d.peso_kg, d.estado, d.plazo_max_horas,
                   d.seguro_carga_fragil, d.temperatura_requerida, d.monitoreo_termico_activo,
                   c.rut AS cliente_rut, c.nombre_completo AS cliente_nombre, c.telefono AS cliente_telefono
            FROM despacho d
            INNER JOIN cliente c ON d.id_cliente = c.id
            ORDER BY d.id DESC
            """;

    private static final String SQL_UPDATE_ESTADO =
            "UPDATE despacho SET estado = ? WHERE codigo = ?";

    private static final String SQL_DELETE =
            "DELETE FROM despacho WHERE codigo = ?";

    private static final String SQL_EXISTS_CODIGO =
            "SELECT 1 FROM despacho WHERE codigo = ? LIMIT 1";

    private static final String SQL_COUNT_BY_CLIENTE =
            "SELECT COUNT(*) FROM despacho WHERE id_cliente = ?";

    private static final String SQL_COUNT_NO_ENTREGADOS_BY_TIPO =
            "SELECT COUNT(*) FROM despacho WHERE id_tipo = ? AND estado <> ?";

    @Override
    public void insertar(Despacho despacho) throws PersistenciaException {
        if (despacho == null) {
            throw new PersistenciaException("El despacho no puede ser nulo.");
        }

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, despacho.getCodigo());
            ps.setInt(3, despacho.getIdCliente());
            ps.setString(4, despacho.getDescripcionCarga());
            ps.setString(5, despacho.getCiudadDestino());
            ps.setDouble(6, despacho.getPesoKg());
            ps.setString(7, despacho.getEstado());

            if (despacho instanceof DespachoExpres expres) {
                ps.setInt(2, TIPO_EXPRES);
                ps.setInt(8, expres.getPlazoMaxHoras());
                ps.setBoolean(9, expres.isSeguroCargaFragil());
                ps.setNull(10, Types.DECIMAL);
                ps.setNull(11, Types.BOOLEAN);
            } else if (despacho instanceof DespachoRefrigerado refrigerado) {
                ps.setInt(2, TIPO_REFRIGERADO);
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.BOOLEAN);
                ps.setDouble(10, refrigerado.getTemperaturaRequerida());
                ps.setBoolean(11, refrigerado.isMonitoreoTermicoActivo());
            } else {
                throw new PersistenciaException("Tipo de despacho no soportado: " + despacho.getClass().getSimpleName());
            }

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el despacho en la base de datos.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    despacho.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new PersistenciaException("Error de integridad al guardar el despacho (código duplicado o cliente inexistente).", e);
            }
            throw new PersistenciaException("Error al insertar el despacho: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Despacho> listarTodos() throws PersistenciaException {
        List<Despacho> despachos = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                despachos.add(mapearDespacho(rs));
            }
            return despachos;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los despachos: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarEstado(String codigo, String nuevoEstado) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new PersistenciaException("El código del despacho es obligatorio para actualizar su estado.");
        }

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_ESTADO)) {

            ps.setString(1, nuevoEstado);
            ps.setString(2, codigo.trim().toUpperCase());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró un despacho con el código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado del despacho: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new PersistenciaException("El código del despacho es obligatorio para eliminar.");
        }

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setString(1, codigo.trim().toUpperCase());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró un despacho con el código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el despacho: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            return false;
        }

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTS_CODIGO)) {

            ps.setString(1, codigo.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar existencia del código de despacho: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorCliente(int idCliente) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_COUNT_BY_CLIENTE)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar despachos por cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarNoEntregadosPorTipo(int idTipo) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_COUNT_NO_ENTREGADOS_BY_TIPO)) {

            ps.setInt(1, idTipo);
            ps.setString(2, Despacho.ESTADO_ENTREGADO);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar despachos no entregados por tipo: " + e.getMessage(), e);
        }
    }

    private Despacho mapearDespacho(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("cliente_rut"),
                rs.getString("cliente_nombre"),
                rs.getString("cliente_telefono")
        );
        cliente.setId(rs.getInt("id_cliente"));

        String codigo = rs.getString("codigo");
        String descripcionCarga = rs.getString("descripcion_carga");
        String ciudadDestino = rs.getString("ciudad_destino");
        double pesoKg = rs.getDouble("peso_kg");
        int idTipo = rs.getInt("id_tipo");

        Despacho despacho;
        if (idTipo == TIPO_EXPRES) {
            int plazoMaxHoras = rs.getInt("plazo_max_horas");
            boolean seguroCargaFragil = rs.getBoolean("seguro_carga_fragil");
            despacho = new DespachoExpres(
                    codigo, cliente, descripcionCarga, ciudadDestino,
                    pesoKg, plazoMaxHoras, seguroCargaFragil
            );
        } else if (idTipo == TIPO_REFRIGERADO) {
            double temperaturaRequerida = rs.getDouble("temperatura_requerida");
            boolean monitoreoTermicoActivo = rs.getBoolean("monitoreo_termico_activo");
            despacho = new DespachoRefrigerado(
                    codigo, cliente, descripcionCarga, ciudadDestino,
                    pesoKg, temperaturaRequerida, monitoreoTermicoActivo
            );
        } else {
            throw new SQLException("Tipo de despacho desconocido en base de datos: " + idTipo);
        }

        despacho.setId(rs.getInt("id"));
        despacho.setEstado(rs.getString("estado"));
        return despacho;
    }
}

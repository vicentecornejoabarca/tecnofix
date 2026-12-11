package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.conexion.ConexionBD;
import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.Notebook;
import cl.duoc.tecnofix.model.OrdenReparacion;
import cl.duoc.tecnofix.model.Smartphone;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class OrdenReparacionDAOImpl implements OrdenReparacionDAO {

    private static final int TIPO_SMARTPHONE = 1;
    private static final int TIPO_NOTEBOOK = 2;

    @Override
    public List<OrdenReparacion> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT o.id, o.codigo, o.id_tipo_equipo, e.nombre AS estado, "
                + "o.falla_reportada, o.costo_base_revision, o.urgente, "
                + "o.sistema_operativo, o.requiere_cambio_pantalla, "
                + "o.almacenamiento_gb, o.tipo_mantencion, "
                + "c.id AS cliente_id, c.rut, c.nombre_completo, c.telefono "
                + "FROM orden_reparacion o "
                + "INNER JOIN cliente c ON o.id_cliente = c.id "
                + "INNER JOIN estado_orden e ON o.id_estado = e.id "
                + "ORDER BY o.id";

        List<OrdenReparacion> lista = new ArrayList<>();

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("cliente_id"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo_equipo");
                String codigo = rs.getString("codigo");
                String estado = rs.getString("estado");
                String falla = rs.getString("falla_reportada");
                double costoBase = rs.getDouble("costo_base_revision");
                boolean urgente = rs.getBoolean("urgente");

                OrdenReparacion orden;
                if (idTipo == TIPO_SMARTPHONE) {
                    orden = new Smartphone(
                            codigo, falla, costoBase, estado, urgente, cliente,
                            rs.getString("sistema_operativo"),
                            rs.getBoolean("requiere_cambio_pantalla")
                    );
                } else {
                    orden = new Notebook(
                            codigo, falla, costoBase, estado, urgente, cliente,
                            rs.getInt("almacenamiento_gb"),
                            rs.getString("tipo_mantencion")
                    );
                }
                orden.setId(id);
                lista.add(orden);
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener el listado de órdenes.", e);
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM orden_reparacion WHERE codigo = ?";

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible verificar el código de la orden.", e);
        }
        return false;
    }

    @Override
    public void insertar(OrdenReparacion orden) throws PersistenciaException {
        String sql = "INSERT INTO orden_reparacion ("
                + "codigo, id_cliente, id_tipo_equipo, id_estado, "
                + "falla_reportada, costo_base_revision, urgente, "
                + "sistema_operativo, requiere_cambio_pantalla, "
                + "almacenamiento_gb, tipo_mantencion"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, orden.getCodigo());
            ps.setInt(2, orden.getCliente().getId());
            ps.setInt(4, obtenerIdEstado(orden.getEstado()));
            ps.setString(5, orden.getFallaReportada());
            ps.setDouble(6, orden.getCostoBaseRevision());
            ps.setBoolean(7, orden.isUrgente());

            asignarParametrosSubtipo(ps, orden);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No fue posible registrar la orden de reparación.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    orden.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la orden de reparación.", e);
        }
    }

    @Override
    public void actualizar(OrdenReparacion orden) throws PersistenciaException {
        String sql = "UPDATE orden_reparacion "
                + "SET codigo = ?, id_cliente = ?, id_tipo_equipo = ?, id_estado = ?, "
                + "falla_reportada = ?, costo_base_revision = ?, urgente = ?, "
                + "sistema_operativo = ?, requiere_cambio_pantalla = ?, "
                + "almacenamiento_gb = ?, tipo_mantencion = ? "
                + "WHERE id = ?";

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, orden.getCodigo());
            ps.setInt(2, orden.getCliente().getId());
            ps.setInt(4, obtenerIdEstado(orden.getEstado()));
            ps.setString(5, orden.getFallaReportada());
            ps.setDouble(6, orden.getCostoBaseRevision());
            ps.setBoolean(7, orden.isUrgente());

            asignarParametrosSubtipo(ps, orden);
            ps.setInt(12, orden.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No fue posible actualizar la orden con id " + orden.getId() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la orden de reparación.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM orden_reparacion WHERE id = ?";

        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No fue posible eliminar la orden con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la orden de reparación.", e);
        }
    }

    private void asignarParametrosSubtipo(PreparedStatement ps, OrdenReparacion orden)
            throws SQLException, PersistenciaException {
        if (orden instanceof Smartphone) {
            Smartphone smartphone = (Smartphone) orden;
            ps.setInt(3, TIPO_SMARTPHONE);
            ps.setString(8, smartphone.getSistemaOperativo());
            ps.setBoolean(9, smartphone.isRequiereCambioPantalla());
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
        } else if (orden instanceof Notebook) {
            Notebook notebook = (Notebook) orden;
            ps.setInt(3, TIPO_NOTEBOOK);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.BOOLEAN);
            ps.setInt(10, notebook.getAlmacenamientoGb());
            ps.setString(11, notebook.getTipoMantencion());
        } else {
            throw new PersistenciaException("Tipo de orden no soportado.");
        }
    }

    private int obtenerIdEstado(String estado) throws PersistenciaException {
        int indice = OrdenReparacion.ESTADOS_VALIDOS.indexOf(estado);
        if (indice < 0) {
            throw new PersistenciaException("Estado de orden inválido: " + estado);
        }
        return indice + 1;
    }

    private Connection conectar() throws PersistenciaException {
        try {
            return ConexionBD.getConnection();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }
    }
}

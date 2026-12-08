package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.database.ConexionBD;
import cl.duoc.rutalimpia.model.Acceso;
import cl.duoc.rutalimpia.model.Contratante;
import cl.duoc.rutalimpia.model.EstadoOrden;
import cl.duoc.rutalimpia.model.LimpiezaTapices;
import cl.duoc.rutalimpia.model.LimpiezaVidrios;
import cl.duoc.rutalimpia.model.Material;
import cl.duoc.rutalimpia.model.OrdenLimpieza;
import cl.duoc.rutalimpia.model.Tratamiento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a la tabla orden_limpieza con JDBC. */
public class OrdenLimpiezaDAOImpl implements OrdenLimpiezaDAO {

    // Ids de la tabla tipo_orden
    private static final int TIPO_VIDRIOS = 1;
    private static final int TIPO_TAPICES = 2;

    // JOIN con contratante y tipo_orden para reconstruir el objeto completo
    private static final String SELECT_BASE =
            "SELECT o.id, o.codigo, o.descripcion, o.cantidad_visitas, o.estado, "
            + "o.metros_cuadrados, o.acceso, o.material, o.tratamiento, "
            + "t.nombre AS tipo, "
            + "c.id AS contratante_id, c.codigo AS contratante_codigo, "
            + "c.nombre AS contratante_nombre, c.correo AS contratante_correo "
            + "FROM orden_limpieza o "
            + "JOIN contratante c ON c.id = o.contratante_id "
            + "JOIN tipo_orden t ON t.id = o.tipo_id";

    @Override
    public List<OrdenLimpieza> listarTodas() throws SQLException {
        List<OrdenLimpieza> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY o.codigo";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public Optional<OrdenLimpieza> buscarPorCodigo(String codigo) throws SQLException {
        String sql = SELECT_BASE + " WHERE o.codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }
        return Optional.empty();
    }

    // Cuenta las órdenes del contratante sin contar la indicada (0 = no excluir ninguna)
    @Override
    public int contarPorContratanteExcluyendoOrden(int contratanteId, int ordenIdExcluir)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM orden_limpieza WHERE contratante_id = ? AND id <> ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, contratanteId);
            ps.setInt(2, ordenIdExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public OrdenLimpieza insertar(OrdenLimpieza orden) throws SQLException {
        String sql = "INSERT INTO orden_limpieza (tipo_id, codigo, descripcion, cantidad_visitas, "
                + "estado, contratante_id, metros_cuadrados, acceso, material, tratamiento) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, obtenerTipoId(orden));
            ps.setString(2, orden.getCodigo());
            ps.setString(3, orden.getDescripcion());
            ps.setInt(4, orden.getCantidadVisitas());
            ps.setString(5, orden.getEstado().getEtiqueta());
            ps.setInt(6, orden.getContratante().getId());
            asignarDetalle(ps, 7, orden);

            if (ps.executeUpdate() <= 0) {
                throw new SQLException("No se pudo insertar la solicitud.");
            }
            // Se recupera el id que generó MySQL
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    orden.setId(claves.getInt(1));
                }
            }
        }
        return orden;
    }

    // El código y el tipo no se modifican al editar
    @Override
    public boolean actualizar(OrdenLimpieza orden) throws SQLException {
        String sql = "UPDATE orden_limpieza SET descripcion = ?, cantidad_visitas = ?, "
                + "estado = ?, contratante_id = ?, metros_cuadrados = ?, acceso = ?, "
                + "material = ?, tratamiento = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, orden.getDescripcion());
            ps.setInt(2, orden.getCantidadVisitas());
            ps.setString(3, orden.getEstado().getEtiqueta());
            ps.setInt(4, orden.getContratante().getId());
            asignarDetalle(ps, 5, orden);
            ps.setInt(9, orden.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM orden_limpieza WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private int obtenerTipoId(OrdenLimpieza orden) {
        return (orden instanceof LimpiezaVidrios) ? TIPO_VIDRIOS : TIPO_TAPICES;
    }

    // Asigna los 4 parámetros del detalle (metros, acceso, material, tratamiento).
    // Los que no corresponden al tipo se guardan como NULL.
    private void asignarDetalle(PreparedStatement ps, int inicio, OrdenLimpieza orden)
            throws SQLException {
        if (orden instanceof LimpiezaVidrios) {
            LimpiezaVidrios vidrios = (LimpiezaVidrios) orden;
            ps.setInt(inicio, vidrios.getMetrosCuadrados());
            ps.setString(inicio + 1, vidrios.getAcceso().getEtiqueta());
            ps.setNull(inicio + 2, Types.VARCHAR);
            ps.setNull(inicio + 3, Types.VARCHAR);
        } else {
            LimpiezaTapices tapices = (LimpiezaTapices) orden;
            ps.setNull(inicio, Types.INTEGER);
            ps.setNull(inicio + 1, Types.VARCHAR);
            ps.setString(inicio + 2, tapices.getMaterial().getEtiqueta());
            ps.setString(inicio + 3, tapices.getTratamiento().getEtiqueta());
        }
    }

    // Convierte la fila actual en LimpiezaVidrios o LimpiezaTapices según el tipo
    private OrdenLimpieza mapear(ResultSet rs) throws SQLException {
        Contratante contratante = new Contratante(
                rs.getInt("contratante_id"),
                rs.getString("contratante_codigo"),
                rs.getString("contratante_nombre"),
                rs.getString("contratante_correo"));

        int id = rs.getInt("id");
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int visitas = rs.getInt("cantidad_visitas");
        EstadoOrden estado = EstadoOrden.desdeEtiqueta(rs.getString("estado"));
        String tipo = rs.getString("tipo");

        if ("LimpiezaVidrios".equals(tipo)) {
            return new LimpiezaVidrios(id, codigo, descripcion, visitas, estado, contratante,
                    rs.getInt("metros_cuadrados"),
                    Acceso.desdeEtiqueta(rs.getString("acceso")));
        }
        if ("LimpiezaTapices".equals(tipo)) {
            return new LimpiezaTapices(id, codigo, descripcion, visitas, estado, contratante,
                    Material.desdeEtiqueta(rs.getString("material")),
                    Tratamiento.desdeEtiqueta(rs.getString("tratamiento")));
        }
        throw new SQLException("Tipo de solicitud desconocido: " + tipo);
    }
}

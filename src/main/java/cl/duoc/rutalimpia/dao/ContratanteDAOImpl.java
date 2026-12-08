package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.database.ConexionBD;
import cl.duoc.rutalimpia.model.Contratante;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a la tabla contratante con JDBC. */
public class ContratanteDAOImpl implements ContratanteDAO {

    private static final String SELECT_BASE =
            "SELECT id, codigo, nombre, correo FROM contratante";

    @Override
    public List<Contratante> listarTodos() throws SQLException {
        List<Contratante> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY codigo";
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
    public Optional<Contratante> buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + " WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Contratante> buscarPorCodigo(String codigo) throws SQLException {
        String sql = SELECT_BASE + " WHERE codigo = ?";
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

    @Override
    public Contratante insertar(Contratante contratante) throws SQLException {
        String sql = "INSERT INTO contratante (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, contratante.getCodigo());
            ps.setString(2, contratante.getNombre());
            ps.setString(3, contratante.getCorreo());

            if (ps.executeUpdate() <= 0) {
                throw new SQLException("No se pudo insertar el contratante.");
            }
            // Se recupera el id que generó MySQL
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    contratante.setId(claves.getInt(1));
                }
            }
        }
        return contratante;
    }

    // Convierte la fila actual del ResultSet en un Contratante
    private Contratante mapear(ResultSet rs) throws SQLException {
        return new Contratante(
                rs.getInt("id"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("correo"));
    }
}

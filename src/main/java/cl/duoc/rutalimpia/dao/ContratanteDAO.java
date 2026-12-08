package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.model.Contratante;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ContratanteDAO {

    List<Contratante> listarTodos() throws SQLException;

    Optional<Contratante> buscarPorId(int id) throws SQLException;

    Optional<Contratante> buscarPorCodigo(String codigo) throws SQLException;

    Contratante insertar(Contratante contratante) throws SQLException;
}
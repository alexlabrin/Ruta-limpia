package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.model.OrdenLimpieza;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface OrdenLimpiezaDAO {

    List<OrdenLimpieza> listarTodas() throws SQLException;

    Optional<OrdenLimpieza> buscarPorCodigo(String codigo) throws SQLException;

    int contarPorContratanteExcluyendoOrden(int contratanteId, int ordenIdExcluir) throws SQLException;

    OrdenLimpieza insertar(OrdenLimpieza orden) throws SQLException;

    boolean actualizar(OrdenLimpieza orden) throws SQLException;

    boolean eliminar(int id) throws SQLException;
}
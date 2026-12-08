package cl.duoc.rutalimpia.service;

import cl.duoc.rutalimpia.dao.ContratanteDAO;
import cl.duoc.rutalimpia.dao.ContratanteDAOImpl;
import cl.duoc.rutalimpia.dao.OrdenLimpiezaDAO;
import cl.duoc.rutalimpia.dao.OrdenLimpiezaDAOImpl;
import cl.duoc.rutalimpia.model.Contratante;
import cl.duoc.rutalimpia.model.OrdenLimpieza;
import java.sql.SQLException;
import java.util.List;

public class RutaLimpiaService {

    private static final int MAX_ORDENES_POR_CONTRATANTE = 5;

    private final ContratanteDAO contratanteDAO;
    private final OrdenLimpiezaDAO ordenDAO;

    public RutaLimpiaService() {
        this.contratanteDAO = new ContratanteDAOImpl();
        this.ordenDAO = new OrdenLimpiezaDAOImpl();
    }

    // --- CONTRATANTES ---

    public List<Contratante> listarContratantes() throws SQLException {
        return contratanteDAO.listarTodos();
    }

    public Contratante registrarContratante(Contratante contratante) throws SQLException {
        if (contratanteDAO.buscarPorCodigo(contratante.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un contratante con el código " + contratante.getCodigo());
        }
        return contratanteDAO.insertar(contratante);
    }

    public String generarSiguienteCodigoContratante() throws SQLException {
        int max = 0;
        for (Contratante c : contratanteDAO.listarTodos()) {
            String cod = c.getCodigo();
            if (cod != null && cod.startsWith("ENT-")) {
                try {
                    int num = Integer.parseInt(cod.substring(4));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("ENT-%04d", max + 1);
    }

    // --- ÓRDENES DE LIMPIEZA ---

    public List<OrdenLimpieza> listarOrdenes() throws SQLException {
        return ordenDAO.listarTodas();
    }

    public OrdenLimpieza registrarOrden(OrdenLimpieza orden) throws SQLException {
        validarLimiteContratante(orden.getContratante().getId(), 0);

        if (ordenDAO.buscarPorCodigo(orden.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una solicitud con el código " + orden.getCodigo());
        }
        return ordenDAO.insertar(orden);
    }

    public boolean actualizarOrden(OrdenLimpieza orden) throws SQLException {
        validarLimiteContratante(orden.getContratante().getId(), orden.getId());
        return ordenDAO.actualizar(orden);
    }

    public boolean eliminarOrden(int id) throws SQLException {
        return ordenDAO.eliminar(id);
    }

    // Regla R2: Máximo 5 solicitudes registradas por contratante
    private void validarLimiteContratante(int contratanteId, int ordenIdExcluir) throws SQLException {
        int cantidadActual = ordenDAO.contarPorContratanteExcluyendoOrden(contratanteId, ordenIdExcluir);
        if (cantidadActual >= MAX_ORDENES_POR_CONTRATANTE) {
            throw new IllegalArgumentException(
                    "Regla R2: El contratante ya alcanzó el límite máximo de "
                            + MAX_ORDENES_POR_CONTRATANTE + " solicitudes registradas.");
        }
    }

    public String generarSiguienteCodigoOrden() throws SQLException {
        int max = 0;
        for (OrdenLimpieza o : ordenDAO.listarTodas()) {
            String cod = o.getCodigo();
            if (cod != null && cod.startsWith("LIM-")) {
                try {
                    int num = Integer.parseInt(cod.substring(4));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("LIM-%04d", max + 1);
    }
}
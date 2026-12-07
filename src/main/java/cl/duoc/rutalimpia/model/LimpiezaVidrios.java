package cl.duoc.rutalimpia.model;

public class LimpiezaVidrios extends OrdenLimpieza {

    private static final int TARIFA_NORMAL = 50;
    private static final int TARIFA_ESPECIAL = 150;

    private int metrosCuadrados;
    private Acceso acceso;

    public LimpiezaVidrios(int id, String codigo, String descripcion, int cantidadVisitas,
                           EstadoOrden estado, Contratante contratante,
                           int metrosCuadrados, Acceso acceso) {
        super(id, codigo, descripcion, cantidadVisitas, estado, contratante);
        this.metrosCuadrados = validarMetros(metrosCuadrados);
        this.acceso = validarAcceso(acceso);
    }

    public int getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public Acceso getAcceso() {
        return acceso;
    }

    public void setMetrosCuadrados(int metrosCuadrados) {
        this.metrosCuadrados = validarMetros(metrosCuadrados);
    }

    public void setAcceso(Acceso acceso) {
        this.acceso = validarAcceso(acceso);
    }

    // visitas × metros cuadrados × tarifa según el acceso
    @Override
    public int calcularValor() {
        int tarifa = (acceso == Acceso.ESPECIAL) ? TARIFA_ESPECIAL : TARIFA_NORMAL;
        return getCantidadVisitas() * metrosCuadrados * tarifa;
    }

    @Override
    public String getTipo() {
        return "LimpiezaVidrios";
    }

    @Override
    public String obtenerResumen() {
        return "Limpieza de vidrios " + getCodigo() + ": " + getDescripcion()
                + " | " + getCantidadVisitas() + " visita(s), " + metrosCuadrados
                + " m², acceso " + acceso + " | Valor: " + formatearValor(calcularValor());
    }

    private static int validarMetros(int metrosCuadrados) {
        if (metrosCuadrados < 1 || metrosCuadrados > 500) {
            throw new IllegalArgumentException("Los metros cuadrados deben estar entre 1 y 500.");
        }
        return metrosCuadrados;
    }

    private static Acceso validarAcceso(Acceso acceso) {
        if (acceso == null) {
            throw new IllegalArgumentException("El tipo de acceso es obligatorio.");
        }
        return acceso;
    }
}
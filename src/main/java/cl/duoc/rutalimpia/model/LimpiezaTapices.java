package cl.duoc.rutalimpia.model;

public class LimpiezaTapices extends OrdenLimpieza {

    private static final int TARIFA_TELA = 2000;
    private static final int TARIFA_CUERO = 3500;
    private static final int RECARGO_NORMAL = 0;
    private static final int RECARGO_PROFUNDO = 500;

    private Material material;
    private Tratamiento tratamiento;

    public LimpiezaTapices(int id, String codigo, String descripcion, int cantidadVisitas,
                           EstadoOrden estado, Contratante contratante,
                           Material material, Tratamiento tratamiento) {
        super(id, codigo, descripcion, cantidadVisitas, estado, contratante);
        this.material = validarMaterial(material);
        this.tratamiento = validarTratamiento(tratamiento);
    }

    public Material getMaterial() {
        return material;
    }

    public Tratamiento getTratamiento() {
        return tratamiento;
    }

    public void setMaterial(Material material) {
        this.material = validarMaterial(material);
    }

    public void setTratamiento(Tratamiento tratamiento) {
        this.tratamiento = validarTratamiento(tratamiento);
    }

    // visitas × (tarifa por material + recargo por tratamiento)
    @Override
    public int calcularValor() {
        int tarifaMaterial = (material == Material.CUERO) ? TARIFA_CUERO : TARIFA_TELA;
        int recargo = (tratamiento == Tratamiento.PROFUNDO) ? RECARGO_PROFUNDO : RECARGO_NORMAL;
        return getCantidadVisitas() * (tarifaMaterial + recargo);
    }

    @Override
    public String getTipo() {
        return "LimpiezaTapices";
    }

    @Override
    public String obtenerResumen() {
        return "Limpieza de tapices " + getCodigo() + ": " + getDescripcion()
                + " | " + getCantidadVisitas() + " visita(s), material " + material
                + ", tratamiento " + tratamiento + " | Valor: " + formatearValor(calcularValor());
    }

    private static Material validarMaterial(Material material) {
        if (material == null) {
            throw new IllegalArgumentException("El material es obligatorio.");
        }
        return material;
    }

    private static Tratamiento validarTratamiento(Tratamiento tratamiento) {
        if (tratamiento == null) {
            throw new IllegalArgumentException("El tratamiento es obligatorio.");
        }
        return tratamiento;
    }
}
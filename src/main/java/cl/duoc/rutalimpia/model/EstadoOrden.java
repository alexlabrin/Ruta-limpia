package cl.duoc.rutalimpia.model;

public enum EstadoOrden {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoOrden desdeEtiqueta(String etiqueta) {
        for (EstadoOrden estado : values()) {
            if (estado.etiqueta.equals(etiqueta)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado no válido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
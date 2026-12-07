package cl.duoc.rutalimpia.model;

public enum Material {
    TELA("Tela", 2000),
    CUERO("Cuero", 3500);

    private final String etiqueta;
    private final int tarifa;

    Material(String etiqueta, int tarifa) {
        this.etiqueta = etiqueta;
        this.tarifa = tarifa;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getTarifa() {
        return tarifa;
    }

    public static Material desdeEtiqueta(String etiqueta) {
        for (Material opcion : values()) {
            if (opcion.etiqueta.equals(etiqueta)) {
                return opcion;
            }
        }
        throw new IllegalArgumentException("Material no válido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
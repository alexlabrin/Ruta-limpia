package cl.duoc.rutalimpia.model;

public enum Acceso {
    NORMAL("Normal", 50),
    ESPECIAL("Especial", 150);

    private final String etiqueta;
    private final int tarifa;

    Acceso(String etiqueta, int tarifa) {
        this.etiqueta = etiqueta;
        this.tarifa = tarifa;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getTarifa() {
        return tarifa;
    }

    public static Acceso desdeEtiqueta(String etiqueta) {
        for (Acceso opcion : values()) {
            if (opcion.etiqueta.equals(etiqueta)) {
                return opcion;
            }
        }
        throw new IllegalArgumentException("Acceso no válido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
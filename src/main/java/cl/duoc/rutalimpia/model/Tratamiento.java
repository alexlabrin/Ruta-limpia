package cl.duoc.rutalimpia.model;

public enum Tratamiento {
    NORMAL("Normal", 0),
    PROFUNDO("Profundo", 500);

    private final String etiqueta;
    private final int recargo;

    Tratamiento(String etiqueta, int recargo) {
        this.etiqueta = etiqueta;
        this.recargo = recargo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getRecargo() {
        return recargo;
    }

    public static Tratamiento desdeEtiqueta(String etiqueta) {
        for (Tratamiento opcion : values()) {
            if (opcion.etiqueta.equals(etiqueta)) {
                return opcion;
            }
        }
        throw new IllegalArgumentException("Tratamiento no válido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
package cl.duoc.rutalimpia.model;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

public abstract class OrdenLimpieza implements Resumible {

    // Formato del código: LIM- seguido de exactamente 4 dígitos
    private static final Pattern PATRON_CODIGO = Pattern.compile("^LIM-\\d{4}$");

    private int id; // 0 = aún no guardado en la base de datos
    private final String codigo; // inmutable después del registro
    private String descripcion;
    private int cantidadVisitas;
    private EstadoOrden estado;
    private Contratante contratante;

    protected OrdenLimpieza(int id, String codigo, String descripcion, int cantidadVisitas,
                            EstadoOrden estado, Contratante contratante) {
        validarId(id);
        this.id = id;
        this.codigo = validarCodigo(codigo);
        this.descripcion = validarDescripcion(descripcion);
        this.cantidadVisitas = validarVisitas(cantidadVisitas);
        this.estado = validarEstado(estado);
        this.contratante = validarContratante(contratante);
    }

    public abstract int calcularValor();

    public abstract String getTipo();

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public Contratante getContratante() {
        return contratante;
    }

    // Se usa después de insertar en la BD para asignar el id generado
    public void setId(int id) {
        validarId(id);
        this.id = id;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = validarDescripcion(descripcion);
    }

    public void setCantidadVisitas(int cantidadVisitas) {
        this.cantidadVisitas = validarVisitas(cantidadVisitas);
    }

    public void setEstado(EstadoOrden estado) {
        this.estado = validarEstado(estado);
    }

    public void setContratante(Contratante contratante) {
        this.contratante = validarContratante(contratante);
    }

    // Da formato chileno al valor, por ejemplo 12000 -> $12.000
    protected static String formatearValor(int valor) {
        return "$" + NumberFormat.getInstance(Locale.of("es", "CL")).format(valor);
    }

    private static void validarId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El id no puede ser negativo.");
        }
    }

    private static String validarCodigo(String codigo) {
        if (codigo == null) {
            throw new IllegalArgumentException("El código de la solicitud es obligatorio.");
        }
        String limpio = codigo.trim();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new IllegalArgumentException(
                    "El código de la solicitud debe tener el formato LIM-0000 (LIM- y 4 dígitos).");
        }
        return limpio;
    }

    private static String validarDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción de la solicitud es obligatoria.");
        }
        return descripcion.trim();
    }

    private static int validarVisitas(int cantidadVisitas) {
        if (cantidadVisitas < 1 || cantidadVisitas > 100) {
            throw new IllegalArgumentException("La cantidad de visitas debe estar entre 1 y 100.");
        }
        return cantidadVisitas;
    }

    private static EstadoOrden validarEstado(EstadoOrden estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la solicitud es obligatorio.");
        }
        return estado;
    }

    private static Contratante validarContratante(Contratante contratante) {
        if (contratante == null) {
            throw new IllegalArgumentException("La solicitud debe tener un contratante.");
        }
        return contratante;
    }
}
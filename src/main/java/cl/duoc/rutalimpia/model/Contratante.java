package cl.duoc.rutalimpia.model;

import java.util.regex.Pattern;

public class Contratante {

    // ENT- seguido de exactamente 4 dígitos
    private static final Pattern PATRON_CODIGO = Pattern.compile("^ENT-\\d{4}$");
    // texto@dominio.ext (el punto del dominio va escapado)
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private int id;
    private final String codigo;
    private final String nombre;
    private final String correo;

    public Contratante(int id, String codigo, String nombre, String correo) {
        setId(id);

        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim()).matches()) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato ENT-0001");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (correo == null || !PATRON_CORREO.matcher(correo.trim()).matches()) {
            throw new IllegalArgumentException("El correo no tiene un formato válido");
        }

        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.correo = correo.trim();
    }

    public int getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }

    public void setId(int id) {
        // 0 significa "aún no guardado en la base de datos"
        if (id < 0) {
            throw new IllegalArgumentException("El id no puede ser negativo");
        }
        this.id = id;
    }

    @Override
    public String toString() {
        return codigo + " · " + nombre;
    }
}
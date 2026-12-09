package cl.spaceone.model;

public class Sala {

    private int id;
    private String codigo;
    private String nombre;
    private TipoSala tipo;
    private int capacidad;
    private boolean activa;

    public Sala(String codigo, String nombre, TipoSala tipo,
                int capacidad, boolean activa) {
        this.id = 0;
        setCodigo(codigo);
        setNombre(nombre);
        setTipo(tipo);
        setCapacidad(capacidad);
        this.activa = activa;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public TipoSala getTipo() {
        return tipo;
    }

    public void setTipo(TipoSala tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona un tipo de sala.");
        }
        this.tipo = tipo;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException(
                    "La capacidad debe ser mayor que cero.");
        }
        if (tipo == TipoSala.ESTANDAR && capacidad > 8) {
            throw new IllegalArgumentException(
                    "La sala estándar admite máximo 8 personas.");
        }
        if (tipo == TipoSala.DIRECTORIO && capacidad > 20) {
            throw new IllegalArgumentException(
                    "La sala de directorio admite máximo 20 personas.");
        }
        this.capacidad = capacidad;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
}

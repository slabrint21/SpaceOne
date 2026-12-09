package cl.spaceone.model;

public enum TipoSala {

    ESTANDAR("Sala Estándar"),
    DIRECTORIO("Sala de Directorio");

    private final String descripcion;

    TipoSala(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}

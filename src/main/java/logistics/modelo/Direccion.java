package logistics.modelo;


import java.util.Objects;

public record Direccion(String destino, Zona zona, boolean coberturaValida) {
    public Direccion {
        Objects.requireNonNull(destino);
        Objects.requireNonNull(zona);
        if (destino.isBlank()) throw new IllegalArgumentException("Destino vacío");
    }
    public enum Zona { NACIONAL, AMERICA, RESTO_DEL_MUNDO }
}

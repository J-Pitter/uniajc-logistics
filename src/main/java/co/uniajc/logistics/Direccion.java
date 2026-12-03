package co.uniajc.logistics;

public record Direccion(String destino, String zona) {
    public Direccion {
        if (destino.isBlank() || zona.isBlank()) {
            throw new IllegalArgumentException("Indique el destino y la zona");
        }
    }
}

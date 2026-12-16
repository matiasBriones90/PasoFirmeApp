package cl.duoc.pasofirme.model;

public enum EstadoPedido {
    RESERVADA("Reservada"),
    PAGADA("Pagada"),
    ENTREGADA("Entregada");

    private final String nombre;

    EstadoPedido(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public int getOrden() {
        return ordinal() + 1;
    }

    public boolean esUltimo() {
        return ordinal() == values().length - 1;
    }

    public EstadoPedido siguiente() {
        if (esUltimo()) {
            throw new IllegalStateException("La zapatilla ya está " + nombre
                    + " y no puede avanzar a otro estado.");
        }
        return values()[ordinal() + 1];
    }

    public static EstadoPedido desdeOrden(int orden) {
        for (EstadoPedido estado : values()) {
            if (estado.getOrden() == orden) {
                return estado;
            }
        }
        throw new IllegalArgumentException("No existe un estado con el orden " + orden + ".");
    }

    @Override
    public String toString() {
        return nombre;
    }
}

package cl.duoc.pasofirme.model;

import java.util.Locale;

public abstract class Zapatilla implements Garantizable {
    public static final int TALLA_MINIMA = 34;
    public static final int TALLA_MAXIMA = 46;
    public static final int PRECIO_MINIMO = 15000;
    public static final int PRECIO_MAXIMO = 250000;
    public static final int TAMANIO_MAXIMO_IMAGEN = 5 * 1024 * 1024;

    private final String codigo;
    private String marca;
    private String modelo;
    private int talla;
    private int precioBase;
    private EstadoPedido estado;
    private Cliente cliente;
    private byte[] imagen;

    protected Zapatilla(String codigo, String prefijo, String marca, String modelo,
                        int talla, int precioBase, Cliente cliente) {
        this.codigo = validarCodigo(codigo, prefijo);
        setMarca(marca);
        setModelo(modelo);
        setTalla(talla);
        setPrecioBase(precioBase);
        setCliente(cliente);
        this.estado = EstadoPedido.RESERVADA;
    }

    private static String validarCodigo(String codigo, String prefijo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase(Locale.ROOT);
        if (!limpio.matches("Z[ND]-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato ZN-0001 (normal) o ZD-0001 (deportiva).");
        }
        if (!limpio.startsWith(prefijo + "-")) {
            throw new IllegalArgumentException("Para este tipo de zapatilla el código debe empezar con " + prefijo + "-.");
        }
        return limpio;
    }

    public abstract String getTipo();

    public abstract int calcularPrecioFinal();

    public boolean coincide(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase(Locale.ROOT);
        return codigo.toLowerCase(Locale.ROOT).contains(buscado)
                || cliente.getNombre().toLowerCase(Locale.ROOT).contains(buscado)
                || cliente.getRut().toLowerCase(Locale.ROOT).contains(buscado);
    }

    public boolean coincide(String texto, String tipo) {
        boolean tipoCorrecto = tipo == null || "Todos".equals(tipo) || getTipo().equals(tipo);
        return tipoCorrecto && coincide(texto);
    }

    public void avanzarEstado() {
        estado = estado.siguiente();
    }

    public boolean esEditable() {
        return !estado.esUltimo();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public String getNombreCompleto() {
        return marca + " " + modelo;
    }

    public int getTalla() {
        return talla;
    }

    public void setTalla(int talla) {
        if (talla < TALLA_MINIMA || talla > TALLA_MAXIMA) {
            throw new IllegalArgumentException("La talla debe estar entre " + TALLA_MINIMA + " y " + TALLA_MAXIMA + ".");
        }
        this.talla = talla;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < PRECIO_MINIMO || precioBase > PRECIO_MAXIMO) {
            throw new IllegalArgumentException("El precio base debe estar entre $15.000 y $250.000.");
        }
        this.precioBase = precioBase;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debes elegir un cliente o registrar uno nuevo.");
        }
        this.cliente = cliente;
    }

    public byte[] getImagen() {
        return imagen;
    }

    public void setImagen(byte[] imagen) {
        if (imagen == null || imagen.length == 0) {
            throw new IllegalArgumentException("La imagen es obligatoria: elige una foto de la zapatilla.");
        }
        if (imagen.length > TAMANIO_MAXIMO_IMAGEN) {
            throw new IllegalArgumentException("La imagen pesa más de 5 MB. Elige una más liviana.");
        }
        this.imagen = imagen;
    }

    public boolean tieneImagen() {
        return imagen != null && imagen.length > 0;
    }
}

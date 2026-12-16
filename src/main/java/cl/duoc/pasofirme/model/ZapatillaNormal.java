package cl.duoc.pasofirme.model;

public class ZapatillaNormal extends Zapatilla {
    public static final String TIPO = "Normal";
    public static final String PREFIJO = "ZN";
    private static final int COSTO_CAJA_Y_CUIDADO = 5000;
    private static final int MESES_GARANTIA = 3;

    public ZapatillaNormal(String codigo, String marca, String modelo, int talla, int precioBase, Cliente cliente) {
        super(codigo, PREFIJO, marca, modelo, talla, precioBase, cliente);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecioFinal() {
        return getPrecioBase() + COSTO_CAJA_Y_CUIDADO;
    }

    @Override
    public int getMesesGarantia() {
        return MESES_GARANTIA;
    }
}

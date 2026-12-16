package cl.duoc.pasofirme.model;

public class ZapatillaDeportiva extends Zapatilla {
    public static final String TIPO = "Deportiva";
    public static final String PREFIJO = "ZD";
    private static final double RECARGO_TECNOLOGIA = 0.15;
    private static final int MESES_GARANTIA = 6;

    public ZapatillaDeportiva(String codigo, String marca, String modelo, int talla, int precioBase, Cliente cliente) {
        super(codigo, PREFIJO, marca, modelo, talla, precioBase, cliente);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecioFinal() {
        return getPrecioBase() + (int) Math.round(getPrecioBase() * RECARGO_TECNOLOGIA);
    }

    @Override
    public int getMesesGarantia() {
        return MESES_GARANTIA;
    }
}

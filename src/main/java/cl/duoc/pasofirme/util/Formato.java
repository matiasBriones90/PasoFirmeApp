package cl.duoc.pasofirme.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public final class Formato {
    private static final DecimalFormat MILES;

    static {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        MILES = new DecimalFormat("#,##0", simbolos);
    }

    private Formato() {
    }

    public static String pesos(int monto) {
        return "$" + MILES.format(monto);
    }

    public static String pesos(long monto) {
        return "$" + MILES.format(monto);
    }
}

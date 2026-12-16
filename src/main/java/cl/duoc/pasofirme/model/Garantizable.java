package cl.duoc.pasofirme.model;

public interface Garantizable {
    int getMesesGarantia();

    default String describirGarantia() {
        return getMesesGarantia() + " meses de garantía";
    }
}

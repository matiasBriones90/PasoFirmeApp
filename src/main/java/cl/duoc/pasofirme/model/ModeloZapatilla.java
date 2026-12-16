package cl.duoc.pasofirme.model;

import java.util.ArrayList;
import java.util.List;

public record ModeloZapatilla(String tipo, String marca, String nombre, int precioSugerido) {

    private static final List<ModeloZapatilla> CATALOGO = List.of(
            new ModeloZapatilla(ZapatillaDeportiva.TIPO, "Nike", "Pegasus", 119990),
            new ModeloZapatilla(ZapatillaDeportiva.TIPO, "Adidas", "Ultraboost", 179990),
            new ModeloZapatilla(ZapatillaDeportiva.TIPO, "New Balance", "1080", 169990),
            new ModeloZapatilla(ZapatillaDeportiva.TIPO, "Asics", "Gel-Kayano", 159990),
            new ModeloZapatilla(ZapatillaNormal.TIPO, "Converse", "Chuck Taylor", 54990),
            new ModeloZapatilla(ZapatillaNormal.TIPO, "Vans", "Old Skool", 64990),
            new ModeloZapatilla(ZapatillaNormal.TIPO, "Adidas", "Stan Smith", 89990),
            new ModeloZapatilla(ZapatillaNormal.TIPO, "Nike", "Air Force 1", 109990)
    );

    public static List<ModeloZapatilla> delTipo(String tipo) {
        List<ModeloZapatilla> modelos = new ArrayList<>();
        for (ModeloZapatilla modelo : CATALOGO) {
            if (modelo.tipo().equals(tipo)) {
                modelos.add(modelo);
            }
        }
        return modelos;
    }

    public boolean esDe(String marca, String nombre) {
        return this.marca.equalsIgnoreCase(marca) && this.nombre.equalsIgnoreCase(nombre);
    }

    public String nombreArchivo() {
        return marca + " - " + nombre;
    }

    @Override
    public String toString() {
        return marca + " " + nombre;
    }
}

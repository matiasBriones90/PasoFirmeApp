package cl.duoc.pasofirme.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente {
    private static final String FORMATO_RUT = "\\d{7,8}-[\\dK]";
    private static final String FORMATO_TELEFONO = "9\\d{8}";

    private int id;
    private final String rut;
    private String nombre;
    private String telefono;
    private final List<Zapatilla> zapatillas = new ArrayList<>();

    public Cliente(String rut, String nombre, String telefono) {
        this(0, rut, nombre, telefono);
    }

    public Cliente(int id, String rut, String nombre, String telefono) {
        this.id = id;
        this.rut = validarRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    private static String validarRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        String limpio = rut.trim().replace(".", "").toUpperCase();
        if (!limpio.matches(FORMATO_RUT)) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        return limpio;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean esNuevo() {
        return id == 0;
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        if (nombre.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre del cliente debe tener al menos 3 letras.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono del cliente es obligatorio.");
        }
        String limpio = telefono.trim().replace(" ", "");
        if (!limpio.matches(FORMATO_TELEFONO)) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos y empezar con 9, por ejemplo 912345678.");
        }
        this.telefono = limpio;
    }

    public void agregarZapatilla(Zapatilla zapatilla) {
        if (!zapatillas.contains(zapatilla)) {
            zapatillas.add(zapatilla);
        }
    }

    public void quitarZapatilla(Zapatilla zapatilla) {
        zapatillas.remove(zapatilla);
    }

    public List<Zapatilla> getZapatillas() {
        return Collections.unmodifiableList(zapatillas);
    }

    public int cantidadZapatillas() {
        return zapatillas.size();
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}

package cl.duoc.pasofirme.repository;

import cl.duoc.pasofirme.dao.ClienteDAO;
import cl.duoc.pasofirme.dao.PersistenciaException;
import cl.duoc.pasofirme.dao.ZapatillaDAO;
import cl.duoc.pasofirme.model.Cliente;
import cl.duoc.pasofirme.model.EstadoPedido;
import cl.duoc.pasofirme.model.Zapatilla;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ZapatillaRepository {
    private final ZapatillaDAO zapatillaDAO;
    private final ClienteDAO clienteDAO;
    private final ObservableList<Zapatilla> zapatillas = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    public ZapatillaRepository(ZapatillaDAO zapatillaDAO, ClienteDAO clienteDAO) {
        this.zapatillaDAO = zapatillaDAO;
        this.clienteDAO = clienteDAO;
    }

    public void cargar() throws PersistenciaException {
        List<Cliente> clientesBD = clienteDAO.listar();
        Map<Integer, Cliente> clientesPorId = new HashMap<>();
        for (Cliente cliente : clientesBD) {
            clientesPorId.put(cliente.getId(), cliente);
        }
        List<Zapatilla> zapatillasBD = zapatillaDAO.listar(clientesPorId);
        for (Zapatilla zapatilla : zapatillasBD) {
            zapatilla.getCliente().agregarZapatilla(zapatilla);
        }
        clientes.setAll(clientesBD);
        zapatillas.setAll(zapatillasBD);
    }

    public ObservableList<Zapatilla> getZapatillas() {
        return FXCollections.unmodifiableObservableList(zapatillas);
    }

    public ObservableList<Cliente> getClientes() {
        return FXCollections.unmodifiableObservableList(clientes);
    }

    public void registrar(Zapatilla zapatilla) throws PersistenciaException {
        validarAntesDeGuardar(zapatilla);
        String codigo = zapatilla.getCodigo();
        if (existeCodigo(codigo)) {
            throw new IllegalArgumentException("Ya existe una zapatilla con el código " + codigo);
        }
        guardarClienteSiEsNuevo(zapatilla.getCliente());
        zapatillaDAO.insertar(zapatilla);
        zapatilla.getCliente().agregarZapatilla(zapatilla);
        zapatillas.add(zapatilla);
    }

    public void actualizar(Zapatilla modificada) throws PersistenciaException {
        validarAntesDeGuardar(modificada);
        Zapatilla anterior = buscarPorCodigo(modificada.getCodigo())
                .orElseThrow(() -> new IllegalArgumentException("La zapatilla " + modificada.getCodigo()
                        + " ya no existe en la lista."));
        if (!anterior.esEditable()) {
            throw new IllegalStateException("La zapatilla " + anterior.getCodigo()
                    + " ya fue entregada y no se puede editar.");
        }
        modificada.setEstado(anterior.getEstado());
        guardarClienteSiEsNuevo(modificada.getCliente());
        zapatillaDAO.actualizar(modificada);
        anterior.getCliente().quitarZapatilla(anterior);
        modificada.getCliente().agregarZapatilla(modificada);
        zapatillas.set(zapatillas.indexOf(anterior), modificada);
    }

    public EstadoPedido avanzarEstado(Zapatilla zapatilla) throws PersistenciaException {
        EstadoPedido anterior = zapatilla.getEstado();
        zapatilla.avanzarEstado();
        try {
            zapatillaDAO.actualizarEstado(zapatilla.getCodigo(), zapatilla.getEstado());
        } catch (PersistenciaException e) {
            zapatilla.setEstado(anterior);
            throw e;
        }
        int posicion = zapatillas.indexOf(zapatilla);
        if (posicion >= 0) {
            zapatillas.set(posicion, zapatilla);
        }
        return zapatilla.getEstado();
    }

    public void eliminar(Zapatilla zapatilla) throws PersistenciaException {
        if (!zapatilla.esEditable()) {
            throw new IllegalStateException("La zapatilla " + zapatilla.getCodigo()
                    + " ya fue entregada y no se puede eliminar.");
        }
        zapatillaDAO.eliminar(zapatilla.getCodigo());
        zapatilla.getCliente().quitarZapatilla(zapatilla);
        zapatillas.remove(zapatilla);
    }

    public Optional<Zapatilla> buscarPorCodigo(String codigo) {
        for (Zapatilla zapatilla : zapatillas) {
            if (zapatilla.getCodigo().equalsIgnoreCase(codigo)) {
                return Optional.of(zapatilla);
            }
        }
        return Optional.empty();
    }

    public Optional<Cliente> buscarClientePorRut(String rut) {
        String limpio = rut == null ? "" : rut.trim().replace(".", "").toUpperCase();
        for (Cliente cliente : clientes) {
            if (cliente.getRut().equals(limpio)) {
                return Optional.of(cliente);
            }
        }
        return Optional.empty();
    }

    public boolean existeCodigo(String codigo) throws PersistenciaException {
        return buscarPorCodigo(codigo).isPresent() || zapatillaDAO.existeCodigo(codigo);
    }

    public String siguienteCodigo(String prefijo) {
        int mayor = 0;
        for (Zapatilla zapatilla : zapatillas) {
            if (zapatilla.getCodigo().startsWith(prefijo + "-")) {
                mayor = Math.max(mayor, Integer.parseInt(zapatilla.getCodigo().substring(3)));
            }
        }
        return String.format("%s-%04d", prefijo, mayor + 1);
    }

    public int cantidad() {
        return zapatillas.size();
    }

    public int contarPorTipo(String tipo) {
        int total = 0;
        for (Zapatilla zapatilla : zapatillas) {
            if (zapatilla.getTipo().equals(tipo)) {
                total++;
            }
        }
        return total;
    }

    public long sumaPreciosFinales() {
        long suma = 0;
        for (Zapatilla zapatilla : zapatillas) {
            suma += zapatilla.calcularPrecioFinal();
        }
        return suma;
    }

    private void validarAntesDeGuardar(Zapatilla zapatilla) {
        if (!zapatilla.tieneImagen()) {
            throw new IllegalArgumentException("La imagen es obligatoria: elige una foto de la zapatilla.");
        }
    }

    private void guardarClienteSiEsNuevo(Cliente cliente) throws PersistenciaException {
        if (!cliente.esNuevo()) {
            return;
        }
        if (buscarClientePorRut(cliente.getRut()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un cliente con el RUT " + cliente.getRut()
                    + ". Elígelo en la lista de clientes registrados.");
        }
        clienteDAO.insertar(cliente);
        clientes.add(cliente);
    }
}

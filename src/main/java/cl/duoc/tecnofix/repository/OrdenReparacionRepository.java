package cl.duoc.tecnofix.repository;

import cl.duoc.tecnofix.dao.ClienteDAO;
import cl.duoc.tecnofix.dao.OrdenReparacionDAO;
import cl.duoc.tecnofix.dao.PersistenciaException;
import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.Notebook;
import cl.duoc.tecnofix.model.OrdenReparacion;
import cl.duoc.tecnofix.model.Smartphone;

import java.util.List;

public class OrdenReparacionRepository {

    public static final int MAX_ORDENES_POR_CLIENTE = 3;
    public static final int MAX_SMARTPHONES_ACTIVOS = 6;
    public static final int MAX_NOTEBOOKS_ACTIVOS = 5;

    private final OrdenReparacionDAO ordenDAO;
    private final ClienteDAO clienteDAO;

    public OrdenReparacionRepository(OrdenReparacionDAO ordenDAO, ClienteDAO clienteDAO) {
        this.ordenDAO = ordenDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<OrdenReparacion> listarOrdenes() throws PersistenciaException {
        return ordenDAO.obtenerTodos();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public Cliente guardarOActualizarCliente(Cliente cliente) throws PersistenciaException {
        Cliente existente = clienteDAO.buscarPorRut(cliente.getRut());
        if (existente != null) {
            existente.setNombreCompleto(cliente.getNombreCompleto());
            existente.setTelefono(cliente.getTelefono());
            clienteDAO.actualizar(existente);
            return existente;
        }
        clienteDAO.insertar(cliente);
        return cliente;
    }

    public void registrarOrden(OrdenReparacion nueva) throws PersistenciaException {
        if (ordenDAO.existeCodigo(nueva.getCodigo())) {
            throw new IllegalArgumentException("Ya existe una orden registrada con el código " + nueva.getCodigo() + ".");
        }
        List<OrdenReparacion> actuales = ordenDAO.obtenerTodos();
        validarReglasNegocio(nueva, actuales, false);
        ordenDAO.insertar(nueva);
    }

    public void actualizarOrden(OrdenReparacion editada) throws PersistenciaException {
        List<OrdenReparacion> actuales = ordenDAO.obtenerTodos();
        validarReglasNegocio(editada, actuales, true);
        ordenDAO.actualizar(editada);
    }

    public void eliminarOrden(int id) throws PersistenciaException {
        ordenDAO.eliminar(id);
    }

    private void validarReglasNegocio(OrdenReparacion orden, List<OrdenReparacion> actuales, boolean esEdicion) {
        int ordenesCliente = 0;
        int smartphonesActivos = 0;
        int notebooksActivos = 0;

        for (OrdenReparacion actual : actuales) {
            if (esEdicion && actual.getId() == orden.getId()) {
                continue;
            }
            if (actual.getCliente().getId() == orden.getCliente().getId()) {
                ordenesCliente++;
            }
            if (!OrdenReparacion.ESTADO_ENTREGADO.equals(actual.getEstado())) {
                if (actual instanceof Smartphone) {
                    smartphonesActivos++;
                } else if (actual instanceof Notebook) {
                    notebooksActivos++;
                }
            }
        }

        if (ordenesCliente >= MAX_ORDENES_POR_CLIENTE) {
            throw new IllegalArgumentException(
                    "El cliente " + orden.getCliente().getNombreCompleto()
                            + " ya tiene el máximo de " + MAX_ORDENES_POR_CLIENTE + " órdenes permitidas."
            );
        }

        if (!OrdenReparacion.ESTADO_ENTREGADO.equals(orden.getEstado())) {
            if (orden instanceof Smartphone && smartphonesActivos >= MAX_SMARTPHONES_ACTIVOS) {
                throw new IllegalArgumentException(
                        "No se pueden ingresar más smartphones: capacidad máxima de " + MAX_SMARTPHONES_ACTIVOS + " equipos activos."
                );
            }
            if (orden instanceof Notebook && notebooksActivos >= MAX_NOTEBOOKS_ACTIVOS) {
                throw new IllegalArgumentException(
                        "No se pueden ingresar más notebooks: capacidad máxima de " + MAX_NOTEBOOKS_ACTIVOS + " equipos activos."
                );
            }
        }
    }
}

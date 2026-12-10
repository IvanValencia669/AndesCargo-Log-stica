package com.example.andescargologistica.repository;

import com.example.andescargologistica.dao.ClienteDAO;
import com.example.andescargologistica.dao.ClienteDAOImpl;
import com.example.andescargologistica.dao.DespachoDAO;
import com.example.andescargologistica.dao.DespachoDAOImpl;
import com.example.andescargologistica.dao.PersistenciaException;
import com.example.andescargologistica.model.Cliente;
import com.example.andescargologistica.model.Despacho;
import com.example.andescargologistica.model.DespachoExpres;
import com.example.andescargologistica.model.DespachoRefrigerado;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DespachoRepository {

    public static final int MAX_DESPACHOS_POR_CLIENTE = 3;
    public static final int MAX_EXPRES_ACTIVOS = 5;
    public static final int MAX_REFRIGERADOS_ACTIVOS = 4;

    private final DespachoDAO despachoDAO;
    private final ClienteDAO clienteDAO;

    public DespachoRepository() {
        this(new DespachoDAOImpl(), new ClienteDAOImpl());
    }

    public DespachoRepository(DespachoDAO despachoDAO, ClienteDAO clienteDAO) {
        this.despachoDAO = despachoDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Despacho> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = clienteDAO.listarTodos();
        Map<Integer, Cliente> clientesPorId = new HashMap<>();
        for (Cliente cliente : clientes) {
            clientesPorId.put(cliente.getId(), cliente);
        }

        List<Despacho> despachos = despachoDAO.listarTodos();
        for (Despacho despacho : despachos) {
            Cliente cliente = clientesPorId.get(despacho.getIdCliente());
            if (cliente != null) {
                despacho.setCliente(cliente);
            }
        }
        return despachos;
    }

    public Despacho buscarPorCodigo(String codigo) throws PersistenciaException {
        Despacho despacho = despachoDAO.buscarPorCodigo(codigo);
        if (despacho != null) {
            Cliente cliente = clienteDAO.buscarPorId(despacho.getIdCliente());
            if (cliente != null) {
                despacho.setCliente(cliente);
            }
        }
        return despacho;
    }

    public void registrar(Despacho despacho) throws PersistenciaException {
        if (despacho == null) {
            throw new IllegalArgumentException("El despacho no puede ser nulo.");
        }

        Cliente cliente = clienteDAO.buscarPorId(despacho.getIdCliente());
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente seleccionado no existe en el sistema.");
        }

        if (despachoDAO.existeCodigo(despacho.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un despacho registrado con el código " + despacho.getCodigo() + ".");
        }

        if (despachoDAO.contarPorCliente(despacho.getIdCliente()) >= MAX_DESPACHOS_POR_CLIENTE) {
            throw new IllegalArgumentException(
                    "El cliente " + cliente.getNombreCompleto() + " ya alcanzó el máximo permitido de "
                            + MAX_DESPACHOS_POR_CLIENTE + " despachos."
            );
        }

        validarCupoTipoActivo(despacho);

        despacho.setCliente(cliente);
        despachoDAO.insertar(despacho);
    }

    public void actualizar(Despacho despacho) throws PersistenciaException {
        if (despacho == null) {
            throw new IllegalArgumentException("El despacho no puede ser nulo.");
        }

        Despacho actual = despachoDAO.buscarPorCodigo(despacho.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException("No existe un despacho registrado con el código " + despacho.getCodigo() + ".");
        }

        if (Despacho.ESTADO_ENTREGADO.equals(actual.getEstado())) {
            throw new IllegalArgumentException("No se puede editar un despacho que ya se encuentra Entregado.");
        }

        if (!actual.getClass().equals(despacho.getClass())) {
            throw new IllegalArgumentException("No se puede cambiar el tipo de un despacho ya registrado.");
        }

        Cliente cliente = clienteDAO.buscarPorId(despacho.getIdCliente());
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente seleccionado no existe en el sistema.");
        }

        if (despacho.getIdCliente() != actual.getIdCliente()
                && despachoDAO.contarPorCliente(despacho.getIdCliente()) >= MAX_DESPACHOS_POR_CLIENTE) {
            throw new IllegalArgumentException(
                    "El cliente " + cliente.getNombreCompleto() + " ya alcanzó el máximo permitido de "
                            + MAX_DESPACHOS_POR_CLIENTE + " despachos."
            );
        }

        despacho.setId(actual.getId());
        despacho.setEstado(actual.getEstado());
        despacho.setCliente(cliente);
        despachoDAO.actualizar(despacho);
    }

    public String avanzarEstado(String codigo) throws PersistenciaException {
        Despacho actual = despachoDAO.buscarPorCodigo(codigo);
        if (actual == null) {
            throw new IllegalArgumentException("No existe un despacho registrado con el código " + codigo + ".");
        }
        String siguienteEstado = actual.obtenerSiguienteEstado();
        despachoDAO.actualizarEstado(actual.getCodigo(), siguienteEstado);
        return siguienteEstado;
    }

    public String avanzarEstado(Despacho despacho) throws PersistenciaException {
        if (despacho == null) {
            throw new IllegalArgumentException("Debe seleccionar un despacho para avanzar su estado.");
        }
        String siguienteEstado = avanzarEstado(despacho.getCodigo());
        despacho.setEstado(siguienteEstado);
        return siguienteEstado;
    }

    public void eliminar(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un despacho para eliminar.");
        }
        despachoDAO.eliminar(codigo);
    }

    public int contarActivosExpres() throws PersistenciaException {
        return despachoDAO.contarNoEntregadosPorTipo(DespachoDAO.TIPO_EXPRES);
    }

    public int contarActivosRefrigerados() throws PersistenciaException {
        return despachoDAO.contarNoEntregadosPorTipo(DespachoDAO.TIPO_REFRIGERADO);
    }

    private void validarCupoTipoActivo(Despacho despacho) throws PersistenciaException {
        if (despacho instanceof DespachoExpres) {
            if (contarActivosExpres() >= MAX_EXPRES_ACTIVOS) {
                throw new IllegalArgumentException(
                        "Se alcanzó el límite simultáneo de " + MAX_EXPRES_ACTIVOS
                                + " despachos exprés no entregados."
                );
            }
        } else if (despacho instanceof DespachoRefrigerado) {
            if (contarActivosRefrigerados() >= MAX_REFRIGERADOS_ACTIVOS) {
                throw new IllegalArgumentException(
                        "Se alcanzó el límite simultáneo de " + MAX_REFRIGERADOS_ACTIVOS
                                + " despachos refrigerados no entregados."
                );
            }
        } else {
            throw new IllegalArgumentException("Tipo de despacho no reconocido.");
        }
    }
}
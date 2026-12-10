package com.example.andescargologistica.repository;

import com.example.andescargologistica.dao.ClienteDAO;
import com.example.andescargologistica.dao.ClienteDAOImpl;
import com.example.andescargologistica.dao.DespachoDAO;
import com.example.andescargologistica.dao.DespachoDAOImpl;
import com.example.andescargologistica.dao.PersistenciaException;
import com.example.andescargologistica.model.Cliente;

import java.util.List;

public class ClienteRepository {

    private final ClienteDAO clienteDAO;
    private final DespachoDAO despachoDAO;

    public ClienteRepository() {
        this(new ClienteDAOImpl(), new DespachoDAOImpl());
    }

    public ClienteRepository(ClienteDAO clienteDAO, DespachoDAO despachoDAO) {
        this.clienteDAO = clienteDAO;
        this.despachoDAO = despachoDAO;
    }

    public List<Cliente> listarTodos() throws PersistenciaException {
        return clienteDAO.listarTodos();
    }

    public Cliente buscarPorId(int id) throws PersistenciaException {
        return clienteDAO.buscarPorId(id);
    }

    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        return clienteDAO.buscarPorRut(rut);
    }

    public void registrar(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
    }

    public void actualizar(Cliente cliente) throws PersistenciaException {
        if (cliente == null || cliente.getId() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cliente válido para actualizar.");
        }
        Cliente existente = clienteDAO.buscarPorRut(cliente.getRut());
        if (existente != null && existente.getId() != cliente.getId()) {
            throw new IllegalArgumentException("Ya existe otro cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.actualizar(cliente);
    }

    public void eliminar(int idCliente) throws PersistenciaException {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("Identificador de cliente inválido.");
        }
        if (despachoDAO.contarPorCliente(idCliente) > 0) {
            throw new IllegalArgumentException("No se puede eliminar el cliente porque tiene despachos asociados.");
        }
        clienteDAO.eliminar(idCliente);
    }
}


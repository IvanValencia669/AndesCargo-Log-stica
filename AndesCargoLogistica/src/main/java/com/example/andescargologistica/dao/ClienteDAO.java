package com.example.andescargologistica.dao;

import com.example.andescargologistica.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    void insertar(Cliente cliente) throws PersistenciaException;
    Cliente buscarPorRut(String rut) throws PersistenciaException;
    List<Cliente> listarTodos() throws PersistenciaException;
}

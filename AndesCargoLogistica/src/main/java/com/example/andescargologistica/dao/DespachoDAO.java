package com.example.andescargologistica.dao;

import com.example.andescargologistica.model.Despacho;
import java.util.List;

public interface DespachoDAO {
    void insertar(Despacho despacho) throws PersistenciaException;
    List<Despacho> listarTodos() throws PersistenciaException;
    void actualizarEstado(String codigo, String nuevoEstado) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    boolean existeCodigo(String codigo) throws PersistenciaException;
    int contarPorCliente(int idCliente) throws PersistenciaException;
    int contarNoEntregadosPorTipo(int idTipo) throws PersistenciaException;
}

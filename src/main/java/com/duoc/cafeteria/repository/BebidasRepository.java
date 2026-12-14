package com.duoc.cafeteria.repository;

import com.duoc.cafeteria.dao.BebidasDaoException;
import com.duoc.cafeteria.model.Bebida;

import java.util.List;

public interface BebidasRepository {
    List<Bebida> obtenerBebidas() throws BebidasDaoException;
    Bebida obtenerBebidaPorId(Long id) throws BebidasDaoException;
    void crearBebida(Bebida bebida) throws BebidasDaoException;
    void actualizarBebida(Long id, Bebida bebida) throws BebidasDaoException;
    void eliminarBebidaPorId(Long id) throws BebidasDaoException;
}

package com.br.interfaces;

import java.util.List;

/** Contrato genérico de CRUD implementado pelos serviços de cadastro. */
public interface InterfaceCrud<T, ID> {
    T inserir(T entidade);
    T buscar(ID id);
    T editar(ID id, T entidade);
    void deletar(ID id);
    List<T> listarTodos();
}

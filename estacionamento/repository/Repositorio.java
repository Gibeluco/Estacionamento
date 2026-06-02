package repository;

import java.util.List;

/**
 * INTERFACE genérica para repositórios CSV.
 * Requisito: uso de interface no projeto.
 */
public interface Repositorio<T> {
    void    salvar(T obj);
    void    atualizar(T obj);
    void    excluir(String id);
    T       buscarPorId(String id);
    List<T> listarTodos();
    void    salvarTodos(List<T> lista);
}

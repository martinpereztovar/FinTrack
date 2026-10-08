package repository;

import exceptions.TransacaoNaoEncontradaException;
import model.Entidade;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface Repositorio<T extends Entidade> {
    T adicionar(T entidade);

    void adicionarTodos(Collection<? extends T> entidades);

    void atualizar(T entidade) throws TransacaoNaoEncontradaException;

    void remover(int id) throws TransacaoNaoEncontradaException;

    Optional<T> buscarPorId(int id);

    List<T> listarTodos();
}

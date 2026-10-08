package repository;

import exceptions.TransacaoNaoEncontradaException;
import model.Entidade;
import utils.Colecoes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class RepositorioGenerico<T extends Entidade> implements Repositorio<T> {
    private final Map<Integer, T> elementos = new LinkedHashMap<>();
    private int proximoId = 1;

    @Override
    public T adicionar(T entidade) {
        entidade.setId(proximoId++);
        elementos.put(entidade.getId(), entidade);
        return entidade;
    }

    @Override
    public void adicionarTodos(Collection<? extends T> entidades) {
        for (T entidade : entidades) {
            adicionar(entidade);
        }
    }

    @Override
    public void atualizar(T entidade) throws TransacaoNaoEncontradaException {
        if (entidade.getId() == null || !elementos.containsKey(entidade.getId())) {
            throw new TransacaoNaoEncontradaException("Registro com ID " + entidade.getId() + " não encontrado.");
        }
        elementos.put(entidade.getId(), entidade);
    }

    @Override
    public void remover(int id) throws TransacaoNaoEncontradaException {
        if (elementos.remove(id) == null) {
            throw new TransacaoNaoEncontradaException("Registro com ID " + id + " não encontrado.");
        }
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return Optional.ofNullable(elementos.get(id));
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(elementos.values());
    }

    public List<T> filtrar(Predicate<? super T> criterio) {
        return Colecoes.filtrar(elementos.values(), criterio);
    }

    public void copiarPara(Collection<? super T> destino) {
        destino.addAll(elementos.values());
    }
}

package repository;

import exceptions.TransacaoNaoEncontradaException;
import model.Entidade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.Colecoes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositorioGenericoTest {

    static class Item implements Entidade {
        private Integer id;
        private final String nome;

        Item(String nome) {
            this.nome = nome;
        }

        @Override
        public Integer getId() {
            return id;
        }

        @Override
        public void setId(Integer id) {
            this.id = id;
        }

        String getNome() {
            return nome;
        }
    }

    static class ItemEspecial extends Item {
        ItemEspecial(String nome) {
            super(nome);
        }
    }

    private RepositorioGenerico<Item> repositorio;

    @BeforeEach
    void preparar() {
        repositorio = new RepositorioGenerico<>();
    }

    @Test
    void adicionarAtribuiIdsSequenciais() {
        Item a = repositorio.adicionar(new Item("a"));
        Item b = repositorio.adicionar(new Item("b"));

        assertEquals(1, a.getId());
        assertEquals(2, b.getId());
        assertEquals(2, repositorio.listarTodos().size());
    }

    @Test
    void adicionarTodosAceitaSubclasses() {
        List<ItemEspecial> especiais = List.of(new ItemEspecial("x"), new ItemEspecial("y"));

        repositorio.adicionarTodos(especiais);

        assertEquals(2, repositorio.listarTodos().size());
    }

    @Test
    void removerTiraElementoDaLista() throws TransacaoNaoEncontradaException {
        Item a = repositorio.adicionar(new Item("a"));

        repositorio.remover(a.getId());

        assertTrue(repositorio.listarTodos().isEmpty());
    }

    @Test
    void removerIdInexistenteLancaExcecao() {
        assertThrows(TransacaoNaoEncontradaException.class, () -> repositorio.remover(99));
    }

    @Test
    void atualizarIdInexistenteLancaExcecao() {
        Item solto = new Item("solto");
        solto.setId(42);

        assertThrows(TransacaoNaoEncontradaException.class, () -> repositorio.atualizar(solto));
    }

    @Test
    void buscarPorIdDevolveVazioQuandoNaoExiste() {
        assertTrue(repositorio.buscarPorId(1).isEmpty());
    }

    @Test
    void filtrarUsaCriterioDeSuperclasse() {
        repositorio.adicionar(new Item("abc"));
        repositorio.adicionar(new Item("xyz"));

        List<Item> resultado = repositorio.filtrar((Object o) -> ((Item) o).getNome().startsWith("a"));

        assertEquals(1, resultado.size());
    }

    @Test
    void copiarParaAceitaListaDeSuperTipo() {
        repositorio.adicionar(new Item("a"));
        List<Entidade> destino = new ArrayList<>();

        repositorio.copiarPara(destino);

        assertEquals(1, destino.size());
    }

    @Test
    void colecoesSomarSomaValores() {
        List<BigDecimal> valores = List.of(new BigDecimal("0.10"), new BigDecimal("0.20"));

        BigDecimal total = Colecoes.somar(valores, v -> v);

        assertEquals(new BigDecimal("0.30"), total);
    }
}

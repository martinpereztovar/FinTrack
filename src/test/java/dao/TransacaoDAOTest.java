package dao;

import exceptions.PersistenciaException;
import exceptions.TransacaoNaoEncontradaException;
import model.TipoTransacao;
import model.Transacao;
import model.TransacaoMensal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransacaoDAOTest {
    private static final LocalDate DATA = LocalDate.of(2025, 3, 10);

    private Connection conexao;
    private TransacaoDAO dao;

    @BeforeEach
    void abrirBancoEmMemoria() {
        conexao = Conexao.abrir(Conexao.URL_MEMORIA);
        dao = new TransacaoDAO(conexao);
    }

    @AfterEach
    void fecharBanco() throws SQLException {
        conexao.close();
    }

    private Transacao nova(String descricao, String valor, TipoTransacao tipo) {
        return new Transacao(null, descricao, new BigDecimal(valor), tipo, DATA);
    }

    @Test
    void adicionarGeraIdEPersisteTodosOsCampos() {
        Transacao salva = dao.adicionar(nova("Salário", "3000.50", TipoTransacao.RECEITA));

        assertNotNull(salva.getId());
        Transacao lida = dao.buscarPorId(salva.getId()).orElseThrow();
        assertEquals("Salário", lida.getDescricao());
        assertEquals(new BigDecimal("3000.50"), lida.getValor());
        assertEquals(TipoTransacao.RECEITA, lida.getTipo());
        assertEquals(DATA, lida.getData());
        assertNull(lida.getRecorrenciaId());
    }

    @Test
    void observacaoEhPersistidaEPodeSerNula() throws Exception {
        Transacao com = nova("com", "1", TipoTransacao.DESPESA);
        com.setObservacao("linha 1\nlinha 2");
        Transacao sem = nova("sem", "1", TipoTransacao.DESPESA);
        dao.adicionar(com);
        dao.adicionar(sem);

        assertEquals("linha 1\nlinha 2", dao.buscarPorId(com.getId()).orElseThrow().getObservacao());
        assertNull(dao.buscarPorId(sem.getId()).orElseThrow().getObservacao());

        com.setObservacao(null);
        dao.atualizar(com);
        assertNull(dao.buscarPorId(com.getId()).orElseThrow().getObservacao());
    }

    @Test
    void valoresDecimaisNaoPerdemPrecisao() {
        dao.adicionar(nova("a", "19.99", TipoTransacao.DESPESA));
        dao.adicionar(nova("b", "0.01", TipoTransacao.DESPESA));

        List<Transacao> todas = dao.listarTodos();

        assertEquals(new BigDecimal("19.99"), todas.get(0).getValor());
        assertEquals(new BigDecimal("0.01"), todas.get(1).getValor());
    }

    @Test
    void listarTodosDevolveNaOrdemDeInsercao() {
        dao.adicionar(nova("primeira", "1", TipoTransacao.RECEITA));
        dao.adicionar(nova("segunda", "2", TipoTransacao.DESPESA));

        List<Transacao> todas = dao.listarTodos();

        assertEquals(2, todas.size());
        assertEquals("primeira", todas.get(0).getDescricao());
    }

    @Test
    void buscarPorIdInexistenteDevolveVazio() {
        assertTrue(dao.buscarPorId(999).isEmpty());
    }

    @Test
    void atualizarAlteraOsDadosNoBanco() throws Exception {
        Transacao t = dao.adicionar(nova("antes", "10", TipoTransacao.RECEITA));
        t.setDescricao("depois");
        t.setValor(new BigDecimal("25.75"));
        t.setTipo(TipoTransacao.DESPESA);
        t.setData(DATA.plusDays(3));

        dao.atualizar(t);

        Transacao lida = dao.buscarPorId(t.getId()).orElseThrow();
        assertEquals("depois", lida.getDescricao());
        assertEquals(new BigDecimal("25.75"), lida.getValor());
        assertEquals(TipoTransacao.DESPESA, lida.getTipo());
        assertEquals(DATA.plusDays(3), lida.getData());
    }

    @Test
    void atualizarIdInexistenteLancaExcecao() {
        Transacao fantasma = new Transacao(999, "x", BigDecimal.TEN, TipoTransacao.RECEITA, DATA);

        assertThrows(TransacaoNaoEncontradaException.class, () -> dao.atualizar(fantasma));
    }

    @Test
    void removerApagaORegistro() throws Exception {
        Transacao t = dao.adicionar(nova("a", "1", TipoTransacao.RECEITA));

        dao.remover(t.getId());

        assertTrue(dao.listarTodos().isEmpty());
    }

    @Test
    void removerIdInexistenteLancaExcecao() {
        assertThrows(TransacaoNaoEncontradaException.class, () -> dao.remover(999));
    }

    @Test
    void adicionarTodosPersisteTodas() {
        dao.adicionarTodos(List.of(nova("a", "1", TipoTransacao.RECEITA), nova("b", "2", TipoTransacao.DESPESA)));

        assertEquals(2, dao.listarTodos().size());
    }

    @Test
    void adicionarTodosFazRollbackQuandoUmaFalha() {
        Transacao valida = nova("valida", "1", TipoTransacao.RECEITA);
        Transacao invalida = new Transacao(null, "orfa", BigDecimal.TEN, TipoTransacao.RECEITA, DATA, 999);

        assertThrows(PersistenciaException.class, () -> dao.adicionarTodos(List.of(valida, invalida)));

        assertTrue(dao.listarTodos().isEmpty());
    }

    @Test
    void textoComSqlNaDescricaoEhGravadoLiteralmente() {
        String malicioso = "x'); DROP TABLE transacoes; --";

        dao.adicionar(nova(malicioso, "1", TipoTransacao.DESPESA));

        List<Transacao> todas = dao.listarTodos();
        assertEquals(1, todas.size());
        assertEquals(malicioso, todas.get(0).getDescricao());
    }

    @Test
    void removerRegraMantemOcorrenciasSemVinculo() throws Exception {
        RecorrenciaDAO recorrencias = new RecorrenciaDAO(conexao);
        TransacaoMensal regra = recorrencias.adicionar(new TransacaoMensal(null, "Salário",
                new BigDecimal("100"), TipoTransacao.RECEITA, DATA, 10));
        Transacao ocorrencia = dao.adicionar(regra.gerarOcorrencia(java.time.YearMonth.of(2025, 3)));
        assertEquals(regra.getId(), dao.buscarPorId(ocorrencia.getId()).orElseThrow().getRecorrenciaId());

        recorrencias.remover(regra.getId());

        Transacao lida = dao.buscarPorId(ocorrencia.getId()).orElseThrow();
        assertNull(lida.getRecorrenciaId());
    }
}

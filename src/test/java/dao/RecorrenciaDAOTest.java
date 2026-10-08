package dao;

import exceptions.TransacaoNaoEncontradaException;
import model.TipoTransacao;
import model.TransacaoMensal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class RecorrenciaDAOTest {
    private Connection conexao;
    private RecorrenciaDAO dao;

    @BeforeEach
    void abrirBancoEmMemoria() {
        conexao = Conexao.abrir(Conexao.URL_MEMORIA);
        dao = new RecorrenciaDAO(conexao);
    }

    @AfterEach
    void fecharBanco() throws SQLException {
        conexao.close();
    }

    private TransacaoMensal nova() {
        return new TransacaoMensal(null, "Netflix", new BigDecimal("39.90"), TipoTransacao.DESPESA,
                LocalDate.of(2025, 1, 15), 15);
    }

    @Test
    void adicionarPersisteTodosOsCampos() {
        TransacaoMensal salva = dao.adicionar(nova());

        TransacaoMensal lida = dao.buscarPorId(salva.getId()).orElseThrow();
        assertEquals("Netflix", lida.getDescricao());
        assertEquals(new BigDecimal("39.90"), lida.getValor());
        assertEquals(TipoTransacao.DESPESA, lida.getTipo());
        assertEquals(LocalDate.of(2025, 1, 15), lida.getDataInicio());
        assertEquals(15, lida.getDiaDoMes());
        assertNull(lida.getGeradoAte());
    }

    @Test
    void observacaoDaRegraEhPersistida() {
        TransacaoMensal regra = nova();
        regra.setObservacao("plano família");

        dao.adicionar(regra);

        assertEquals("plano família", dao.buscarPorId(regra.getId()).orElseThrow().getObservacao());
    }

    @Test
    void atualizarGuardaOMesJaGerado() throws Exception {
        TransacaoMensal regra = dao.adicionar(nova());
        regra.setGeradoAte(YearMonth.of(2025, 3));

        dao.atualizar(regra);

        assertEquals(YearMonth.of(2025, 3), dao.buscarPorId(regra.getId()).orElseThrow().getGeradoAte());
    }

    @Test
    void removerApagaARegra() throws Exception {
        TransacaoMensal regra = dao.adicionar(nova());

        dao.remover(regra.getId());

        assertTrue(dao.listarTodos().isEmpty());
        assertThrows(TransacaoNaoEncontradaException.class, () -> dao.remover(regra.getId()));
    }
}

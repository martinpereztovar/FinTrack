package dao;

import model.Transacao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConexaoTest {

    @Test
    void bancoNoFormatoAntigoGanhaColunaObservacaoSemPerderDados(@TempDir Path pasta) throws Exception {
        String url = "jdbc:sqlite:" + pasta.resolve("antigo.db");
        try (Connection antiga = DriverManager.getConnection(url); Statement st = antiga.createStatement()) {
            st.execute("CREATE TABLE recorrencias (id INTEGER PRIMARY KEY AUTOINCREMENT, descricao VARCHAR(100) NOT NULL,"
                    + " valor DECIMAL(10,2) NOT NULL, tipo VARCHAR(10) NOT NULL, data_inicio DATE NOT NULL,"
                    + " dia_do_mes INTEGER NOT NULL, gerado_ate VARCHAR(7))");
            st.execute("CREATE TABLE transacoes (id INTEGER PRIMARY KEY AUTOINCREMENT, descricao VARCHAR(100) NOT NULL,"
                    + " valor DECIMAL(10,2) NOT NULL, tipo VARCHAR(10) NOT NULL, data DATE NOT NULL,"
                    + " recorrencia_id INTEGER REFERENCES recorrencias(id) ON DELETE SET NULL)");
            st.execute("INSERT INTO transacoes (descricao, valor, tipo, data) VALUES ('Mercado', 389.90, 'DESPESA', '2025-10-08')");
        }

        try (Connection migrada = Conexao.abrir(url)) {
            TransacaoDAO dao = new TransacaoDAO(migrada);
            List<Transacao> todas = dao.listarTodos();

            assertEquals(1, todas.size());
            assertEquals("Mercado", todas.get(0).getDescricao());
            assertEquals(new BigDecimal("389.90"), todas.get(0).getValor());
            assertNull(todas.get(0).getObservacao());

            Transacao nova = todas.get(0);
            nova.setObservacao("agora tem observação");
            dao.atualizar(nova);
            assertEquals("agora tem observação", dao.buscarPorId(nova.getId()).orElseThrow().getObservacao());
        }
    }

    @Test
    void abrirDuasVezesOMesmoBancoNaoFalha(@TempDir Path pasta) throws Exception {
        String url = "jdbc:sqlite:" + pasta.resolve("novo.db");

        Conexao.abrir(url).close();

        assertDoesNotThrow(() -> Conexao.abrir(url).close());
    }
}

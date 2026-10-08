package dao;

import exceptions.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Conexao {
    public static final String URL_PADRAO = "jdbc:sqlite:fintrack.db";
    public static final String URL_MEMORIA = "jdbc:sqlite::memory:";

    private static final Logger LOG = Logger.getLogger(Conexao.class.getName());

    public static Connection abrir() {
        return abrir(URL_PADRAO);
    }

    public static Connection abrir(String url) {
        try {
            Connection conexao = DriverManager.getConnection(url);
            try (Statement st = conexao.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
                criarTabelas(st);
            }
            migrar(conexao);
            return conexao;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Não foi possível abrir o banco " + url, e);
            throw new PersistenciaException("Não foi possível abrir o banco de dados.", e);
        }
    }

    private static void criarTabelas(Statement st) throws SQLException {
        st.execute("""
                CREATE TABLE IF NOT EXISTS recorrencias (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    descricao VARCHAR(100) NOT NULL,
                    valor DECIMAL(10,2) NOT NULL,
                    tipo VARCHAR(10) NOT NULL,
                    data_inicio DATE NOT NULL,
                    dia_do_mes INTEGER NOT NULL,
                    gerado_ate VARCHAR(7),
                    observacao TEXT
                )""");
        st.execute("""
                CREATE TABLE IF NOT EXISTS transacoes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    descricao VARCHAR(100) NOT NULL,
                    valor DECIMAL(10,2) NOT NULL,
                    tipo VARCHAR(10) NOT NULL,
                    data DATE NOT NULL,
                    recorrencia_id INTEGER REFERENCES recorrencias(id) ON DELETE SET NULL,
                    observacao TEXT
                )""");
    }

    /** Bancos criados por versões anteriores não têm a coluna observacao; adiciona sem perder dados. */
    private static void migrar(Connection conexao) throws SQLException {
        garantirColuna(conexao, "transacoes", "observacao", "TEXT");
        garantirColuna(conexao, "recorrencias", "observacao", "TEXT");
    }

    private static void garantirColuna(Connection conexao, String tabela, String coluna, String tipo)
            throws SQLException {
        try (Statement st = conexao.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + tabela + ")")) {
            while (rs.next()) {
                if (coluna.equalsIgnoreCase(rs.getString("name"))) {
                    return;
                }
            }
        }
        try (Statement st = conexao.createStatement()) {
            st.execute("ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + tipo);
        }
    }
}

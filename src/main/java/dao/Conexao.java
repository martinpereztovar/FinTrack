package dao;

import exceptions.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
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
                    gerado_ate VARCHAR(7)
                )""");
        st.execute("""
                CREATE TABLE IF NOT EXISTS transacoes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    descricao VARCHAR(100) NOT NULL,
                    valor DECIMAL(10,2) NOT NULL,
                    tipo VARCHAR(10) NOT NULL,
                    data DATE NOT NULL,
                    recorrencia_id INTEGER REFERENCES recorrencias(id) ON DELETE SET NULL
                )""");
    }
}

package dao;

import exceptions.PersistenciaException;
import exceptions.TransacaoNaoEncontradaException;
import model.Entidade;
import repository.Repositorio;
import utils.Colecoes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

abstract class DaoJdbc<T extends Entidade> implements Repositorio<T> {
    private final Logger log = Logger.getLogger(getClass().getName());
    protected final Connection conexao;

    protected DaoJdbc(Connection conexao) {
        this.conexao = conexao;
    }

    protected abstract String tabela();

    protected abstract String sqlSelect();

    protected abstract String sqlInserir();

    /** UPDATE com o filtro final "WHERE id = ?", logo depois dos parametros de {@link #preencher}. */
    protected abstract String sqlAtualizar();

    protected abstract int totalParametros();

    protected abstract void preencher(PreparedStatement ps, T entidade) throws SQLException;

    protected abstract T mapear(ResultSet rs) throws SQLException;

    @Override
    public T adicionar(T entidade) {
        try {
            inserir(entidade);
            return entidade;
        } catch (SQLException e) {
            throw falha("adicionar", e);
        }
    }

    @Override
    public void adicionarTodos(Collection<? extends T> entidades) {
        try {
            boolean autoCommit = conexao.getAutoCommit();
            conexao.setAutoCommit(false);
            try {
                for (T entidade : entidades) {
                    inserir(entidade);
                }
                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            } finally {
                conexao.setAutoCommit(autoCommit);
            }
        } catch (SQLException e) {
            throw falha("adicionar " + Colecoes.descreverQuantidade(entidades), e);
        }
    }

    @Override
    public void atualizar(T entidade) throws TransacaoNaoEncontradaException {
        int linhas;
        try (PreparedStatement ps = conexao.prepareStatement(sqlAtualizar())) {
            preencher(ps, entidade);
            ps.setObject(totalParametros() + 1, entidade.getId());
            linhas = ps.executeUpdate();
        } catch (SQLException e) {
            throw falha("atualizar", e);
        }
        if (linhas == 0) {
            throw new TransacaoNaoEncontradaException("Registro com ID " + entidade.getId() + " não encontrado.");
        }
    }

    @Override
    public void remover(int id) throws TransacaoNaoEncontradaException {
        int linhas;
        try (PreparedStatement ps = conexao.prepareStatement("DELETE FROM " + tabela() + " WHERE id = ?")) {
            ps.setInt(1, id);
            linhas = ps.executeUpdate();
        } catch (SQLException e) {
            throw falha("remover", e);
        }
        if (linhas == 0) {
            throw new TransacaoNaoEncontradaException("Registro com ID " + id + " não encontrado.");
        }
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        try (PreparedStatement ps = conexao.prepareStatement(sqlSelect() + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw falha("buscar", e);
        }
    }

    @Override
    public List<T> listarTodos() {
        List<T> resultado = new ArrayList<>();
        try (Statement st = conexao.createStatement();
             ResultSet rs = st.executeQuery(sqlSelect() + " ORDER BY id")) {
            while (rs.next()) {
                resultado.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw falha("listar", e);
        }
        return resultado;
    }

    private void inserir(T entidade) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(sqlInserir(), Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, entidade);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    entidade.setId(chaves.getInt(1));
                }
            }
        }
    }

    private PersistenciaException falha(String operacao, SQLException e) {
        log.log(Level.SEVERE, "Erro ao " + operacao + " em " + tabela(), e);
        return new PersistenciaException("Erro ao acessar o banco de dados (" + operacao + ").", e);
    }
}

package dao;

import model.TipoTransacao;
import model.Transacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

public class TransacaoDAO extends DaoJdbc<Transacao> {

    public TransacaoDAO(Connection conexao) {
        super(conexao);
    }

    @Override
    protected String tabela() {
        return "transacoes";
    }

    @Override
    protected String sqlSelect() {
        return "SELECT id, descricao, valor, tipo, data, recorrencia_id, observacao FROM transacoes";
    }

    @Override
    protected String sqlInserir() {
        return "INSERT INTO transacoes (descricao, valor, tipo, data, recorrencia_id, observacao) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected String sqlAtualizar() {
        return "UPDATE transacoes SET descricao = ?, valor = ?, tipo = ?, data = ?, recorrencia_id = ?, "
                + "observacao = ? WHERE id = ?";
    }

    @Override
    protected int totalParametros() {
        return 6;
    }

    @Override
    protected void preencher(PreparedStatement ps, Transacao t) throws SQLException {
        ps.setString(1, t.getDescricao());
        ps.setBigDecimal(2, t.getValor());
        ps.setString(3, t.getTipo().name());
        ps.setString(4, t.getData().toString());
        if (t.getRecorrenciaId() == null) {
            ps.setNull(5, Types.INTEGER);
        } else {
            ps.setInt(5, t.getRecorrenciaId());
        }
        ps.setString(6, t.getObservacao());
    }

    @Override
    protected Transacao mapear(ResultSet rs) throws SQLException {
        int recorrencia = rs.getInt("recorrencia_id");
        Integer recorrenciaId = rs.wasNull() ? null : recorrencia;
        return new Transacao(
                rs.getInt("id"),
                rs.getString("descricao"),
                rs.getBigDecimal("valor"),
                TipoTransacao.valueOf(rs.getString("tipo")),
                LocalDate.parse(rs.getString("data")),
                recorrenciaId,
                rs.getString("observacao"));
    }
}

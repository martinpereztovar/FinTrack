package dao;

import model.TipoTransacao;
import model.TransacaoMensal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.YearMonth;

public class RecorrenciaDAO extends DaoJdbc<TransacaoMensal> {

    public RecorrenciaDAO(Connection conexao) {
        super(conexao);
    }

    @Override
    protected String tabela() {
        return "recorrencias";
    }

    @Override
    protected String sqlSelect() {
        return "SELECT id, descricao, valor, tipo, data_inicio, dia_do_mes, gerado_ate, observacao FROM recorrencias";
    }

    @Override
    protected String sqlInserir() {
        return "INSERT INTO recorrencias (descricao, valor, tipo, data_inicio, dia_do_mes, gerado_ate, observacao) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    }

    @Override
    protected String sqlAtualizar() {
        return "UPDATE recorrencias SET descricao = ?, valor = ?, tipo = ?, data_inicio = ?, dia_do_mes = ?, "
                + "gerado_ate = ?, observacao = ? WHERE id = ?";
    }

    @Override
    protected int totalParametros() {
        return 7;
    }

    @Override
    protected void preencher(PreparedStatement ps, TransacaoMensal r) throws SQLException {
        ps.setString(1, r.getDescricao());
        ps.setBigDecimal(2, r.getValor());
        ps.setString(3, r.getTipo().name());
        ps.setString(4, r.getDataInicio().toString());
        ps.setInt(5, r.getDiaDoMes());
        if (r.getGeradoAte() == null) {
            ps.setNull(6, Types.VARCHAR);
        } else {
            ps.setString(6, r.getGeradoAte().toString());
        }
        ps.setString(7, r.getObservacao());
    }

    @Override
    protected TransacaoMensal mapear(ResultSet rs) throws SQLException {
        TransacaoMensal regra = new TransacaoMensal(
                rs.getInt("id"),
                rs.getString("descricao"),
                rs.getBigDecimal("valor"),
                TipoTransacao.valueOf(rs.getString("tipo")),
                LocalDate.parse(rs.getString("data_inicio")),
                rs.getInt("dia_do_mes"));
        regra.setObservacao(rs.getString("observacao"));
        String geradoAte = rs.getString("gerado_ate");
        if (geradoAte != null) {
            regra.setGeradoAte(YearMonth.parse(geradoAte));
        }
        return regra;
    }
}

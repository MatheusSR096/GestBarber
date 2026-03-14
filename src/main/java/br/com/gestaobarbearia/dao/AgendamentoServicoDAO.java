package br.com.gestaobarbearia.dao;

import br.com.gestaobarbearia.model.Agendamento;
import br.com.gestaobarbearia.model.AgendamentoServico;
import br.com.gestaobarbearia.model.Servico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AgendamentoServicoDAO {
    private final Connection conexao;

    public AgendamentoServicoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void adicionarAgendamentoServico(AgendamentoServico item) throws SQLException {
        String sql = "INSERT INTO Agendamento_Servico (agendamento, servico, valor) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, item.getAgendamento().getIdAgendamento());
            stmt.setInt(2, item.getServico().getIdServico());
            stmt.setFloat(3, item.getValor());
            stmt.executeUpdate();
        }
    }

    public void deletarPorAgendamento(int idAgendamento) throws SQLException {
        String sql = "DELETE FROM Agendamento_Servico WHERE agendamento = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idAgendamento);
            stmt.executeUpdate();
        }
    }

    public List<AgendamentoServico> listarPorAgendamento(int idAgendamento) throws SQLException {
        return listarPorAgendamentos(Collections.singletonList(idAgendamento));
    }

    public List<AgendamentoServico> listarPorAgendamentos(List<Integer> ids) throws SQLException {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                placeholders.append(",");
            }
            placeholders.append("?");
        }
        String sql = "SELECT asv.id_Agendamento_Servico, asv.agendamento, asv.servico, asv.valor, "
                + "s.nome_Servico "
                + "FROM Agendamento_Servico asv "
                + "JOIN Servico s ON asv.servico = s.id_Servico "
                + "WHERE asv.agendamento IN (" + placeholders + ")";
        List<AgendamentoServico> lista = new ArrayList<>();
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            int idx = 1;
            for (Integer id : ids) {
                stmt.setInt(idx++, id);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    AgendamentoServico item = new AgendamentoServico();
                    item.setIdAgendamentoServico(rs.getInt("id_Agendamento_Servico"));
                    Agendamento agendamento = new Agendamento();
                    agendamento.setIdAgendamento(rs.getInt("agendamento"));
                    item.setAgendamento(agendamento);
                    Servico servico = new Servico();
                    servico.setIdServico(rs.getInt("servico"));
                    servico.setNomeServico(rs.getString("nome_Servico"));
                    item.setServico(servico);
                    item.setValor(rs.getFloat("valor"));
                    lista.add(item);
                }
            }
        }
        return lista;
    }
}

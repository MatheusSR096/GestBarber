package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import br.com.gestaobarbearia.model.Servico;

public class ServicoDAO {
	private Connection conexao;
	
	public ServicoDAO(Connection conexao) {
		this.conexao = conexao;
	}
		
	private Servico mapResultSetToServico(ResultSet resultSet) throws SQLException {
		Servico servico = new Servico();
		
		servico.setIdServico(resultSet.getInt("id_Servico"));
		servico.setNomeServico(resultSet.getString("nome_Servico"));
		servico.setDescricaoServico(resultSet.getString("descricao_Servico"));
		servico.setDuracaoMinutosServico(resultSet.getInt("duracao_minutos_Servico"));
		servico.setPrecoServico(resultSet.getFloat("preco_Servico"));
		servico.setAtivoServico(resultSet.getBoolean("ativo_Servico"));
		Timestamp createdAt = resultSet.getTimestamp("created_at_Servico");
		if (createdAt != null) {
			servico.setCreatedAtServico(createdAt.toLocalDateTime());
		}
		Timestamp updatedAt = resultSet.getTimestamp("updated_at_Servico");
		if (updatedAt != null) {
			servico.setUpdatedAtServico(updatedAt.toLocalDateTime());
		}
		
		return servico;
	}
	
	public void adicionarServico(Servico servico) throws SQLException {
		String sql = "INSERT INTO Servico ("
				+ "nome_Servico, descricao_Servico, duracao_minutos_Servico, preco_Servico, ativo_Servico, created_at_Servico, updated_at_Servico)"
				+ " VALUES (?, ?, ?, ?, ?, NOW(), NOW())";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setString(1, servico.getNomeServico());
			stmt.setString(2, servico.getDescricaoServico());
			stmt.setInt(3, servico.getDuracaoMinutosServico());
			stmt.setFloat(4, servico.getPrecoServico());
			stmt.setBoolean(5, servico.isAtivoServico());
			
			stmt.executeUpdate();
		}
	}
	
	public Servico buscarServicoPorId(int idServico) throws SQLException {
		String sql = "SELECT * FROM Servico WHERE id_Servico = ?";
		Servico servico = null;
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setInt(1, idServico);
			
			try (ResultSet resultSet = stmt.executeQuery()) {
				if (resultSet.next()) {
					servico = mapResultSetToServico(resultSet);
				}
			}
		}
		return servico;
	}
	
	public List<Servico> listarServicos() throws SQLException {
		String sql = "SELECT * FROM Servico ORDER BY nome_Servico";
		List<Servico> servicos = new ArrayList<>();
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql);
			 ResultSet resultSet = stmt.executeQuery()) {
			
			while(resultSet.next()) {
				servicos.add(mapResultSetToServico(resultSet));
			}
		}
		
		return servicos;
	}

	public List<Servico> listarServicosAtivos() throws SQLException {
		String sql = "SELECT * FROM Servico WHERE ativo_Servico = true ORDER BY nome_Servico";
		List<Servico> servicos = new ArrayList<>();
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql);
			 ResultSet resultSet = stmt.executeQuery()) {
			
			while(resultSet.next()) {
				servicos.add(mapResultSetToServico(resultSet));
			}
		}
		
		return servicos;
	}

	public void atualizarServico(Servico servico) throws SQLException {
		String sql = "UPDATE Servico SET "
				+ "nome_Servico = ?, descricao_Servico = ?, duracao_minutos_Servico = ?, preco_Servico = ?, "
				+ "ativo_Servico = ?, updated_at_Servico = NOW() "
				+ "WHERE id_Servico = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setString(1, servico.getNomeServico());
			stmt.setString(2, servico.getDescricaoServico());
			stmt.setInt(3, servico.getDuracaoMinutosServico());
			stmt.setFloat(4, servico.getPrecoServico());
			stmt.setBoolean(5, servico.isAtivoServico());
			stmt.setInt(6, servico.getIdServico());
			
			stmt.executeUpdate();
		}
	}
	
	public void desativarServico(int idServico) throws SQLException {
		String sql = "UPDATE Servico SET ativo_Servico = false WHERE id_Servico = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setInt(1, idServico);
			stmt.executeUpdate();
		}
	}

	public void excluirServico(int idServico) throws SQLException {
		String sql = "DELETE FROM Servico WHERE id_Servico = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setInt(1, idServico);
			stmt.executeUpdate();
		}
	}
}

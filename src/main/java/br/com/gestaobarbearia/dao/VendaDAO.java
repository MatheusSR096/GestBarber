package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import br.com.gestaobarbearia.model.Venda;

public class VendaDAO {
	private Connection conexao;
	
	public VendaDAO(Connection conexao) {
		this.conexao = conexao;
	}
		
	private Venda mapResultSetToVenda(ResultSet resultSet) throws SQLException {
		Venda venda = new Venda();
		
		venda.setIdVenda(resultSet.getInt("id_Venda"));
		venda.setFormaPagamentoVenda(resultSet.getString("forma_pagamento_Venda"));
		venda.setCategoriaVenda(resultSet.getString("categoria_Venda"));
		venda.setObservacoesVenda(resultSet.getString("observacoes_Venda"));
		
		Timestamp createdAt = resultSet.getTimestamp("created_at_Venda");
		if (createdAt != null) {
			venda.setCreatedAtVenda(createdAt.toLocalDateTime());
		}
		Timestamp updatedAt = resultSet.getTimestamp("updated_at_Venda");
		if (updatedAt != null) {
			venda.setUpdatedAtVenda(updatedAt.toLocalDateTime());
		}
		
		return venda;
	}

	public int adicionarVenda(Venda venda) throws SQLException {
		String sql = "INSERT INTO Venda ("
				+ "forma_pagamento_Venda, categoria_Venda, observacoes_Venda, created_at_Venda, updated_at_Venda)"
				+ " VALUES (?, ?, ?, NOW(), NOW())";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) { 
			stmt.setString(1, venda.getFormaPagamentoVenda());
			stmt.setString(2, venda.getCategoriaVenda());
			stmt.setString(3, venda.getObservacoesVenda());
			
			stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
		}
        return -1; 
	}
	
	public Venda buscarVendaPorId(int idVenda) throws SQLException {
		String sql = "SELECT * FROM Venda WHERE id_Venda = ?";
		Venda venda = null;
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setInt(1, idVenda);
			
			try (ResultSet resultSet = stmt.executeQuery()) {
				if (resultSet.next()) {
					venda = mapResultSetToVenda(resultSet);
				}
			}
		}
		return venda;
	}
	
	public List<Venda> listarVendas() throws SQLException {
		String sql = "SELECT * FROM Venda ORDER BY created_at_Venda DESC";
		List<Venda> vendas = new ArrayList<>();
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql);
			 ResultSet resultSet = stmt.executeQuery()) {
			
			while(resultSet.next()) {
				vendas.add(mapResultSetToVenda(resultSet));
			}
		}
		
		return vendas;
	}

	public List<Venda> listarVendasPorBarbeiro(int idBarbeiro) throws SQLException {
		String sql = "SELECT * FROM Venda ORDER BY created_at_Venda DESC";
		List<Venda> vendas = new ArrayList<>();

		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			try (ResultSet resultSet = stmt.executeQuery()) {
				while (resultSet.next()) {
					vendas.add(mapResultSetToVenda(resultSet));
				}
			}
		}
		return vendas;
	}

	public void atualizarVenda(Venda venda) throws SQLException {
		String sql = "UPDATE Venda SET "
				+ "forma_pagamento_Venda = ?, categoria_Venda = ?, observacoes_Venda = ?, "
				+ "updated_at_Venda = NOW() "
				+ "WHERE id_Venda = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setString(1, venda.getFormaPagamentoVenda());
			stmt.setString(2, venda.getCategoriaVenda());
			stmt.setString(3, venda.getObservacoesVenda());
			stmt.setInt(4, venda.getIdVenda());
			
			stmt.executeUpdate();
		}
	}

	public void excluirVenda(int idVenda) throws SQLException {
		String deleteItens = "DELETE FROM Item_Venda WHERE venda = ?";
		String deleteVenda = "DELETE FROM Venda WHERE id_Venda = ?";

		try (PreparedStatement stmtItens = conexao.prepareStatement(deleteItens);
				PreparedStatement stmtVenda = conexao.prepareStatement(deleteVenda)) {
			stmtItens.setInt(1, idVenda);
			stmtItens.executeUpdate();
			stmtVenda.setInt(1, idVenda);
			stmtVenda.executeUpdate();
		}
	}
}

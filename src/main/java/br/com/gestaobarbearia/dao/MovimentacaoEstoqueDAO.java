package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import br.com.gestaobarbearia.model.MovimentacaoEstoque;
import br.com.gestaobarbearia.model.Produto;

public class MovimentacaoEstoqueDAO {
	private Connection conexao;
	
	public MovimentacaoEstoqueDAO(Connection conexao) {
		this.conexao = conexao;
	}
	
	private MovimentacaoEstoque mapResultSetToMovimentacao(ResultSet resultSet) throws SQLException {
		MovimentacaoEstoque mov = new MovimentacaoEstoque();
		
		mov.setIdMovimentacaoEstoque(resultSet.getInt("id_Movimentacao_Estoque"));
		mov.setTipoMovimentacaoEstoque(resultSet.getString("tipo_Movimentacao_Est"));
		mov.setQuantidadeMovimentacaoEstoque(resultSet.getInt("quantidade_Movimentacao_Est"));
		mov.setMotivoMovimentacaoEstoque(resultSet.getString("motivo"));
		
		Timestamp dataMov = resultSet.getTimestamp("data_Movimentacao_Est");
		if (dataMov != null) {
			mov.setDataMovimentacaoEstoque(dataMov.toLocalDateTime());
		}
		
		Produto produto = new Produto();
		produto.setIdProduto(resultSet.getInt("produto")); 
		
		try {
			produto.setNomeProduto(resultSet.getString("nome_Produto"));
		} catch (SQLException e) {
		}
		
		mov.setProduto(produto);
		
		return mov;
	}
	
	public void adicionarMovimentacao(MovimentacaoEstoque mov) throws Exception {
		String sql = "INSERT INTO Movimentacao_Estoque ("
				+ "produto, tipo_Movimentacao_Est, quantidade_Movimentacao_Est, motivo, data_Movimentacao_Est)"
				+ " VALUES (?, ?, ?, ?, ?)";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setInt(1, mov.getProduto().getIdProduto());
			stmt.setString(2, mov.getTipoMovimentacaoEstoque());
			stmt.setInt(3, mov.getQuantidadeMovimentacaoEstoque());
			stmt.setString(4, mov.getMotivoMovimentacaoEstoque());
			stmt.setTimestamp(5, Timestamp.valueOf(mov.getDataMovimentacaoEstoque()));
			
			stmt.executeUpdate();
		}
	}
	
	public MovimentacaoEstoque buscarMovimentacaoPorId(int idMovimentacao) throws Exception {
		String sql = "SELECT me.*, p.nome_Produto "
                   + "FROM Movimentacao_Estoque me "
                   + "INNER JOIN Produto p ON me.produto = p.id_Produto "
                   + "WHERE me.id_Movimentacao_Estoque = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setInt(1, idMovimentacao);
			
			try (ResultSet resultSet = stmt.executeQuery()) {
				if (resultSet.next()) {
					return mapResultSetToMovimentacao(resultSet);
				}
			}
		}
		return null;
	}
	
	public List<MovimentacaoEstoque> listarMovimentacoes() throws Exception {
		String sql = "SELECT me.*, p.nome_Produto "
                   + "FROM Movimentacao_Estoque me "
                   + "INNER JOIN Produto p ON me.produto = p.id_Produto "
                   + "ORDER BY me.data_Movimentacao_Est DESC";
                   
		List<MovimentacaoEstoque> movimentacoes = new ArrayList<>();
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql);
			 ResultSet resultSet = stmt.executeQuery()) {
			
			while(resultSet.next()) {
				movimentacoes.add(mapResultSetToMovimentacao(resultSet));
			}
		}
		
		return movimentacoes;
	}
	
	public void excluirMovimentacao(int idMovimentacao) throws Exception {
		String sql = "DELETE FROM Movimentacao_Estoque WHERE id_Movimentacao_Estoque = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setInt(1, idMovimentacao);
			stmt.executeUpdate();
		}
	}

	public void atualizarMovimentacao(MovimentacaoEstoque mov) throws Exception {
		String sql = "UPDATE Movimentacao_Estoque SET "
				+ "tipo_Movimentacao_Est = ?, quantidade_Movimentacao_Est = ?, motivo = ? "
				+ "WHERE id_Movimentacao_Estoque = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setString(1, mov.getTipoMovimentacaoEstoque());
			stmt.setInt(2, mov.getQuantidadeMovimentacaoEstoque());
			stmt.setString(3, mov.getMotivoMovimentacaoEstoque());
			stmt.setInt(4, mov.getIdMovimentacaoEstoque());
			stmt.executeUpdate();
		}
	}
}

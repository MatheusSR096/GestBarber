package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import br.com.gestaobarbearia.model.Produto;

public class ProdutoDAO {
	private Connection conexao;
	
	public ProdutoDAO(Connection conexao) {
		this.conexao = conexao;
	}
		
	private Produto mapResultSetToProduto(ResultSet resultSet) throws SQLException {
		Produto produto = new Produto();
		
		produto.setIdProduto(resultSet.getInt("id_Produto"));
		produto.setNomeProduto(resultSet.getString("nome_Produto"));
		produto.setDescricaoProduto(resultSet.getString("descricao_Produto"));
		produto.setTipoProduto(resultSet.getString("tipo_Produto"));
		produto.setPrecoCustoProduto(resultSet.getFloat("preco_custo_Produto"));
		produto.setPrecoVendaProduto(resultSet.getFloat("preco_venda_Produto"));
		produto.setEstoqueMinimoProduto(resultSet.getInt("estoque_minimo_Produto"));
		produto.setEstoqueAtualProduto(resultSet.getInt("estoque_atual_Produto"));
		Timestamp createdAt = resultSet.getTimestamp("created_at_Produto");
		if (createdAt != null) {
			produto.setCreatedAtProduto(createdAt.toLocalDateTime());
		}
		Timestamp updatedAt = resultSet.getTimestamp("updated_at_Produto");
		if (updatedAt != null) {
			produto.setUpdatedAtProduto(updatedAt.toLocalDateTime());
		}
		
		return produto;
	}
	
	public void adicionarProduto(Produto produto) throws SQLException {
		String sql = "INSERT INTO Produto ("
				+ "nome_Produto, descricao_Produto, tipo_Produto, preco_custo_Produto, preco_venda_Produto, "
				+ "estoque_minimo_Produto, estoque_atual_Produto, created_at_Produto, updated_at_Produto)"
				+ " VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setString(1, produto.getNomeProduto());
			stmt.setString(2, produto.getDescricaoProduto());
			stmt.setString(3, produto.getTipoProduto());
			stmt.setFloat(4, produto.getPrecoCustoProduto());
			stmt.setFloat(5, produto.getPrecoVendaProduto());
			stmt.setInt(6, produto.getEstoqueMinimoProduto());
			stmt.setInt(7, produto.getEstoqueAtualProduto());
			
			stmt.executeUpdate();
		}
	}
	
	public Produto buscarProdutoPorId(int idProduto) throws SQLException {
		String sql = "SELECT * FROM Produto WHERE id_Produto = ?";
		Produto produto = null;
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setInt(1, idProduto);
			
			try (ResultSet resultSet = stmt.executeQuery()) {
				if (resultSet.next()) {
					produto = mapResultSetToProduto(resultSet);
				}
			}
		}
		return produto;
	}
	
	public List<Produto> listarProdutos() throws SQLException {
		String sql = "SELECT * FROM Produto ORDER BY nome_Produto";
		List<Produto> produtos = new ArrayList<>();
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql);
			 ResultSet resultSet = stmt.executeQuery()) {
			
			while(resultSet.next()) {
				produtos.add(mapResultSetToProduto(resultSet));
			}
		}
		
		return produtos;
	}

	public void atualizarProduto(Produto produto) throws SQLException {
		String sql = "UPDATE Produto SET "
				+ "nome_Produto = ?, descricao_Produto = ?, tipo_Produto = ?, preco_custo_Produto = ?, "
				+ "preco_venda_Produto = ?, estoque_minimo_Produto = ?, estoque_atual_Produto = ?, "
				+ "updated_at_Produto = NOW() "
				+ "WHERE id_Produto = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setString(1, produto.getNomeProduto());
			stmt.setString(2, produto.getDescricaoProduto());
			stmt.setString(3, produto.getTipoProduto());
			stmt.setFloat(4, produto.getPrecoCustoProduto());
			stmt.setFloat(5, produto.getPrecoVendaProduto());
			stmt.setInt(6, produto.getEstoqueMinimoProduto());
			stmt.setInt(7, produto.getEstoqueAtualProduto());
			stmt.setInt(8, produto.getIdProduto());
			
			stmt.executeUpdate();
		}
	}
	
	public void atualizarEstoque(int idProduto, int novoEstoqueAtual) throws SQLException {
		String sql = "UPDATE Produto SET estoque_atual_Produto = ?, updated_at_Produto = NOW() WHERE id_Produto = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setInt(1, novoEstoqueAtual);
			stmt.setInt(2, idProduto);
			stmt.executeUpdate();
		}
	}

	public void excluirProduto(int idProduto) throws SQLException {
		String sql = "DELETE FROM Produto WHERE id_Produto = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setInt(1, idProduto);
			stmt.executeUpdate();
		}
	}
}

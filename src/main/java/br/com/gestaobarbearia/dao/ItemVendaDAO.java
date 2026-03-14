package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.com.gestaobarbearia.model.ItemVenda;
import br.com.gestaobarbearia.model.Venda; 
import br.com.gestaobarbearia.model.Produto; 
import br.com.gestaobarbearia.model.Servico; 

public class ItemVendaDAO {
	private Connection conexao;
	
	public ItemVendaDAO(Connection conexao) {
		this.conexao = conexao;
	}
	
	private ItemVenda mapResultSetToItemVenda(ResultSet resultSet) throws SQLException {
		ItemVenda itemVenda = new ItemVenda();
				
		Venda venda = new Venda();
		venda.setIdVenda(resultSet.getInt("venda"));
		itemVenda.setVenda(venda);
		
		int idProduto = resultSet.getInt("produto");
		if (!resultSet.wasNull() && idProduto > 0) {
			Produto produto = new Produto();
			produto.setIdProduto(idProduto);
			itemVenda.setProduto(produto);
		}
		
		int idServico = resultSet.getInt("servico");
		if (!resultSet.wasNull() && idServico > 0) {
			Servico servico = new Servico();
			servico.setIdServico(idServico);
			itemVenda.setServico(servico);
		}
				
		itemVenda.setQuantidadeItemVenda(resultSet.getInt("quantidade_Item_Venda"));
		itemVenda.setValorUnitarioItemVenda(resultSet.getFloat("valor_unitario_Item_Venda"));
		
		return itemVenda;
	}
	
	public void adicionarItemVenda(ItemVenda itemVenda) throws SQLException {
		String sql = "INSERT INTO Item_Venda ("
                + "venda, produto, servico, quantidade_Item_Venda, valor_unitario_Item_Venda"
                + ") VALUES (?, ?, ?, ?, ?)";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setInt(1, itemVenda.getVenda().getIdVenda());
			
            if (itemVenda.getProduto() != null) {
                stmt.setInt(2, itemVenda.getProduto().getIdProduto());
            } else {
                stmt.setNull(2, java.sql.Types.INTEGER);
            }
            
            if (itemVenda.getServico() != null) {
                stmt.setInt(3, itemVenda.getServico().getIdServico());
            } else {
                stmt.setNull(3, java.sql.Types.INTEGER);
            }
			
			stmt.setInt(4, itemVenda.getQuantidadeItemVenda());
			stmt.setFloat(5, itemVenda.getValorUnitarioItemVenda());
			
			stmt.executeUpdate();
		}
	}
	
    public List<ItemVenda> listarItensPorVenda(int idVenda) throws SQLException {
		String sql = "SELECT * FROM Item_Venda WHERE venda = ? ORDER BY venda";
		List<ItemVenda> itens = new ArrayList<>();
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setInt(1, idVenda);
			
			try (ResultSet resultSet = stmt.executeQuery()) {
				while (resultSet.next()) {
					itens.add(mapResultSetToItemVenda(resultSet));
				}
			}
		}
		return itens;
	}
	
	public void excluirItemVenda(int idVenda, Integer idProduto, Integer idServico) throws SQLException {
		StringBuilder sql = new StringBuilder("DELETE FROM Item_Venda WHERE venda = ?");
		if (idProduto != null) {
			sql.append(" AND produto = ?");
		}
		if (idServico != null) {
			sql.append(" AND servico = ?");
		}

        try (PreparedStatement stmt = conexao.prepareStatement(sql.toString())) {
            int idx = 1;
            stmt.setInt(idx++, idVenda);
			if (idProduto != null) {
				stmt.setInt(idx++, idProduto);
			}
			if (idServico != null) {
				stmt.setInt(idx++, idServico);
			}
            stmt.executeUpdate();
        }
    }
}

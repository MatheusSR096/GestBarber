package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException; 

import br.com.gestaobarbearia.model.Agendamento;
import br.com.gestaobarbearia.model.Barbeiro; 
import br.com.gestaobarbearia.model.Cliente; 

// Classe DAO para manipulação dos Agendamentos no banco de dados
public class AgendamentoDAO {
	
	private Connection conexao;
	
	// Construtor da classe AgendamentoDAO, que recebe uma conexão
	public AgendamentoDAO(Connection conexao) {
		this.conexao = conexao;
	}
	
	// Método para inserir um novo agendamento no banco de dados.
	public void adicionarAgendamento(Agendamento agendamento) throws SQLException { 
		
		String sql = "INSERT INTO Agendamento "
	               + "(barbeiro, cliente, data_Agendamento, hora_inicio_Agendamento, hora_fim_Agendamento, "
	               + "status_Agendamento, observacoes, created_at_Agendamento, updated_at_Agendamento) "
	               + "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())"; 
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
		
			// Definição dos valores dos parametros ? na consulta SQL
			stmt.setInt(1, agendamento.getIdBarbeiro());
			stmt.setInt(2, agendamento.getIdCliente());
			stmt.setDate(3, java.sql.Date.valueOf(agendamento.getDataAgendamento()));
			stmt.setTime(4, java.sql.Time.valueOf(agendamento.getHoraInicioAgendamento()));
			stmt.setTime(5, java.sql.Time.valueOf(agendamento.getHoraFimAgendamento()));
			stmt.setString(6, agendamento.getStatusAgendamento());
			stmt.setString(7, agendamento.getObservacoesAgendamento());			
			stmt.executeUpdate();
		}
	}

	public int adicionarAgendamentoRetornandoId(Agendamento agendamento) throws SQLException {
		String sql = "INSERT INTO Agendamento "
	               + "(barbeiro, cliente, data_Agendamento, hora_inicio_Agendamento, hora_fim_Agendamento, "
	               + "status_Agendamento, observacoes, created_at_Agendamento, updated_at_Agendamento) "
	               + "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
		try (PreparedStatement stmt = conexao.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
			stmt.setInt(1, agendamento.getIdBarbeiro());
			stmt.setInt(2, agendamento.getIdCliente());
			stmt.setDate(3, java.sql.Date.valueOf(agendamento.getDataAgendamento()));
			stmt.setTime(4, java.sql.Time.valueOf(agendamento.getHoraInicioAgendamento()));
			stmt.setTime(5, java.sql.Time.valueOf(agendamento.getHoraFimAgendamento()));
			stmt.setString(6, agendamento.getStatusAgendamento());
			stmt.setString(7, agendamento.getObservacoesAgendamento());
			stmt.executeUpdate();
			try (ResultSet keys = stmt.getGeneratedKeys()) {
				if (keys.next()) {
					return keys.getInt(1);
				}
			}
		}
		return 0;
	}
	
	// Método para buscar um agendamento pelo id no banco de dados.
	public Agendamento buscarAgendamentoPorId(int idAgendamento) throws SQLException {
		String sql = "SELECT * FROM Agendamento WHERE id_Agendamento = ?";
	    Agendamento agendamento = null;
	    
	    try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
	    
		    stmt.setInt(1, idAgendamento);
		    
		    try (ResultSet resultSet = stmt.executeQuery()) {
		    
			    if(resultSet.next()) {
			    	agendamento = new Agendamento();
			    	
			    	Barbeiro barbeiro = new Barbeiro();
			    	barbeiro.setIdBarbeiro(resultSet.getInt("barbeiro"));
			    	
			    	Cliente cliente = new Cliente();
			    	cliente.setIdCliente(resultSet.getInt("cliente"));

			    	agendamento.setIdAgendamento(resultSet.getInt("id_Agendamento"));
			    	agendamento.setBarbeiro(barbeiro); 
			    	agendamento.setCliente(cliente); 
			    	agendamento.setDataAgendamento(resultSet.getDate("data_Agendamento").toLocalDate());
			    	agendamento.setHoraInicioAgendamento(resultSet.getTime("hora_inicio_Agendamento").toLocalTime());
			    	agendamento.setHoraFimAgendamento(resultSet.getTime("hora_fim_Agendamento").toLocalTime());
			    	agendamento.setStatusAgendamento(resultSet.getString("status_Agendamento"));
			    	agendamento.setObservacoesAgendamento(resultSet.getString("observacoes"));
			    	java.sql.Timestamp createdAt = resultSet.getTimestamp("created_at_Agendamento");
			    	if (createdAt != null) {
			    		agendamento.setDataCriacaoAgendamento(createdAt.toLocalDateTime());
			    	}
			    }
		    }
	    }
	    return agendamento;
	}
	
	public void atualizarAgendamento(Agendamento agendamento) throws SQLException {
		
		String sql = "UPDATE Agendamento SET "
	               + "barbeiro = ?, "
	               + "cliente = ?, "
	               + "data_Agendamento = ?, "
	               + "hora_inicio_Agendamento = ?, "
	               + "hora_fim_Agendamento = ?, "
	               + "status_Agendamento = ?, "
	               + "observacoes = ?, "
	               + "updated_at_Agendamento = NOW() "
	               + "WHERE id_Agendamento = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
		
			stmt.setInt(1, agendamento.getIdBarbeiro());
			stmt.setInt(2, agendamento.getIdCliente());
			stmt.setDate(3, java.sql.Date.valueOf(agendamento.getDataAgendamento()));
			stmt.setTime(4, java.sql.Time.valueOf(agendamento.getHoraInicioAgendamento()));
			stmt.setTime(5, java.sql.Time.valueOf(agendamento.getHoraFimAgendamento()));
			stmt.setString(6, agendamento.getStatusAgendamento());
			stmt.setString(7, agendamento.getObservacoesAgendamento());
			stmt.setInt(8, agendamento.getIdAgendamento()); 
			
			stmt.executeUpdate();
		}
	}

	public void atualizarStatus(int idAgendamento, String status) throws SQLException {
		String sql = "UPDATE Agendamento SET status_Agendamento = ?, updated_at_Agendamento = NOW() "
				   + "WHERE id_Agendamento = ?";
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setString(1, status);
			stmt.setInt(2, idAgendamento);
			stmt.executeUpdate();
		}
	}
	
	// Método para deletar um agendamento do banco de dados.
	public void deletarAgendamento(int idAgendamento) throws SQLException {
		String sql = "DELETE FROM Agendamento WHERE id_Agendamento = ?";

	    try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
		    stmt.setInt(1, idAgendamento);

		    stmt.executeUpdate();
	    }
	}
	
	// Método para listar todos os agendamentos presentes no banco de dados.
	public List<Agendamento> listarTodosAgendamentos() throws SQLException {
		String sql = "SELECT * FROM Agendamento";
		List<Agendamento> lista = new ArrayList<>();
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql);
		     ResultSet resultSet = stmt.executeQuery()) {
		
		    while (resultSet.next()) {
		        Agendamento agendamento = new Agendamento();

		        Barbeiro barbeiro = new Barbeiro();
		        barbeiro.setIdBarbeiro(resultSet.getInt("barbeiro"));
		        
		        Cliente cliente = new Cliente();
		        cliente.setIdCliente(resultSet.getInt("cliente"));

		        agendamento.setIdAgendamento(resultSet.getInt("id_Agendamento"));
		        agendamento.setBarbeiro(barbeiro); 
		    	agendamento.setCliente(cliente); 
		        agendamento.setDataAgendamento(resultSet.getDate("data_Agendamento").toLocalDate());
		        agendamento.setHoraInicioAgendamento(resultSet.getTime("hora_inicio_Agendamento").toLocalTime());
		        agendamento.setHoraFimAgendamento(resultSet.getTime("hora_fim_Agendamento").toLocalTime());
		        agendamento.setStatusAgendamento(resultSet.getString("status_Agendamento"));
		        agendamento.setObservacoesAgendamento(resultSet.getString("observacoes"));
		        java.sql.Timestamp createdAt = resultSet.getTimestamp("created_at_Agendamento");
		        if (createdAt != null) {
		        	agendamento.setDataCriacaoAgendamento(createdAt.toLocalDateTime());
		        }

		        lista.add(agendamento);
		    }
	    }

	    return lista;
	}
}

package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.com.gestaobarbearia.model.Horario;

public class HorarioDAO {
	private Connection conexao;
	
	public HorarioDAO(Connection conexao) {
		this.conexao = conexao;
	}
	
	private Horario mapResultSetToHorario(ResultSet resultSet) throws SQLException {
		Horario horario = new Horario();
		horario.setIdHorario(resultSet.getInt("id_Horario"));
		horario.setDiaSemanaHorario(resultSet.getString("dia_semana"));
		horario.setHoraInicioHorario(resultSet.getTime("hora_inicio_Horario").toLocalTime());
		horario.setHoraFimHorario(resultSet.getTime("hora_fim_Horario").toLocalTime());
		horario.setAtivoHorario(resultSet.getBoolean("ativo_Horario"));
		br.com.gestaobarbearia.model.Barbeiro barbeiro = new br.com.gestaobarbearia.model.Barbeiro();
		barbeiro.setIdBarbeiro(resultSet.getInt("barbeiro"));
		horario.setBarbeiro(barbeiro);
		return horario;
	}
	
	public void adicionarHorario(Horario horario) throws Exception{
		String sql = "INSERT INTO Horario ("
				+ "barbeiro, dia_semana, hora_inicio_Horario, hora_fim_Horario, ativo_Horario)"
				+ " VALUES (?, ?, ?, ?, ?)";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setInt(1, horario.getIdBarbeiro());
			stmt.setString(2, horario.getDiaSemanaHorario());
			stmt.setTime(3, java.sql.Time.valueOf(horario.getHoraInicioHorario()));
			stmt.setTime(4, java.sql.Time.valueOf(horario.getHoraFimHorario()));
			stmt.setBoolean(5, horario.isAtivoHorario());
			stmt.executeUpdate();
		}
	}
	
	public Horario buscarHorarioPorId(int idHorario) throws Exception{
		String sql = "SELECT * FROM Horario WHERE id_Horario = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setInt(1, idHorario);
			
			try (ResultSet resultSet = stmt.executeQuery()) { 
				if (resultSet.next()) {
					return mapResultSetToHorario(resultSet);
				}
			}
		}
		return null;
	}
	
	public void ExcluirHorario(int idHorario) throws Exception {
		String sql = "DELETE FROM Horario WHERE id_Horario = ?";
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) { 
			stmt.setInt(1, idHorario);
			stmt.executeUpdate();
		}
	}

	public void atualizarHorario(Horario horario) throws Exception {
		String sql = "UPDATE Horario SET "
				+ "barbeiro = ?, dia_semana = ?, hora_inicio_Horario = ?, hora_fim_Horario = ?, ativo_Horario = ? "
				+ "WHERE id_Horario = ?";

		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setInt(1, horario.getIdBarbeiro());
			stmt.setString(2, horario.getDiaSemanaHorario());
			stmt.setTime(3, java.sql.Time.valueOf(horario.getHoraInicioHorario()));
			stmt.setTime(4, java.sql.Time.valueOf(horario.getHoraFimHorario()));
			stmt.setBoolean(5, horario.isAtivoHorario());
			stmt.setInt(6, horario.getIdHorario());
			stmt.executeUpdate();
		}
	}
	
	public List<Horario> listarHorarios() throws Exception {
		String sql = "SELECT * FROM Horario ORDER BY id_Horario";
		List<Horario> horarios = new ArrayList<>();
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql); 
			 ResultSet resultSet = stmt.executeQuery()) { 
			
			while(resultSet.next()) {
				horarios.add(mapResultSetToHorario(resultSet));
			}
		}
		
		return horarios;
	}

	public List<Horario> listarHorariosPorBarbeiro(int idBarbeiro) throws Exception {
		String sql = "SELECT * FROM Horario WHERE barbeiro = ? AND ativo_Horario = true ORDER BY id_Horario";
		List<Horario> horarios = new ArrayList<>();
		
		try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
			stmt.setInt(1, idBarbeiro);
			try (ResultSet resultSet = stmt.executeQuery()) {
				while (resultSet.next()) {
					horarios.add(mapResultSetToHorario(resultSet));
				}
			}
		}
		return horarios;
	}
}

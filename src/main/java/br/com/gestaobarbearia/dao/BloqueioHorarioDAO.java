package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.gestaobarbearia.model.Barbeiro;
import br.com.gestaobarbearia.model.BloqueioHorario;

public class BloqueioHorarioDAO {

    private Connection conexao;

    public BloqueioHorarioDAO(Connection conexao) {
        this.conexao = conexao;
    }

    private BloqueioHorario mapResultSetToBloqueio(ResultSet resultSet) throws SQLException {
        BloqueioHorario bloqueio = new BloqueioHorario();
        bloqueio.setIdBloqueioHorario(resultSet.getInt("id_Bloqueio_Hor"));
        java.sql.Date data = resultSet.getDate("data_Bloqueio_Hor");
        bloqueio.setDataBloqueioHorario(data != null ? data.toLocalDate() : null);
        bloqueio.setHoraInicioBloqueioHorario(resultSet.getTime("hora_inicio_Bloqueio_Hor").toLocalTime());
        bloqueio.setHoraFimBloqueioHorario(resultSet.getTime("hora_fim_Bloqueio_Hor").toLocalTime());

        Barbeiro barbeiro = new Barbeiro();
        barbeiro.setIdBarbeiro(resultSet.getInt("barbeiro")); 

        try {
            String nome = resultSet.getString("nome_Barbeiro");
            if (nome != null) {
                barbeiro.setNomeBarbeiro(nome);
            }
        } catch (SQLException e) {
        }
        
        bloqueio.setBarbeiro(barbeiro);

        return bloqueio;
    }

    public void adicionarBloqueioHorario(BloqueioHorario bloqueio) throws SQLException {
        String sql = "INSERT INTO Bloqueio_Horario ("
                   + "barbeiro, data_Bloqueio_Hor, hora_inicio_Bloqueio_Hor, hora_fim_Bloqueio_Hor) "
                   + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, bloqueio.getIdBarbeiro()); 
            if (bloqueio.getDataBloqueioHorario() != null) {
                stmt.setDate(2, java.sql.Date.valueOf(bloqueio.getDataBloqueioHorario()));
            } else {
                stmt.setDate(2, null);
            }
            stmt.setTime(3, java.sql.Time.valueOf(bloqueio.getHoraInicioBloqueioHorario()));
            stmt.setTime(4, java.sql.Time.valueOf(bloqueio.getHoraFimBloqueioHorario()));
            stmt.executeUpdate();
        }
    }

    public BloqueioHorario buscarBloqueioPorId(int idBloqueio) throws SQLException {
        String sql = "SELECT bh.*, b.nome_Barbeiro "
                   + "FROM Bloqueio_Horario bh "
                   + "INNER JOIN Barbeiro b ON bh.barbeiro = b.id_Barbeiro "
                   + "WHERE bh.id_Bloqueio_Hor = ?";
                   
        BloqueioHorario bloqueio = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idBloqueio);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    bloqueio = mapResultSetToBloqueio(resultSet);
                }
            }
        }
        return bloqueio;
    }

    public List<BloqueioHorario> listarBloqueios() throws SQLException {
        String sql = "SELECT bh.*, b.nome_Barbeiro "
                   + "FROM Bloqueio_Horario bh "
                   + "INNER JOIN Barbeiro b ON bh.barbeiro = b.id_Barbeiro "
                   + "ORDER BY bh.data_Bloqueio_Hor, bh.hora_inicio_Bloqueio_Hor";
        
        List<BloqueioHorario> bloqueios = new ArrayList<>();
        
        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultSet = stmt.executeQuery()) {
            while (resultSet.next()) {
                bloqueios.add(mapResultSetToBloqueio(resultSet));
            }
        }
        return bloqueios;
    }

    public List<BloqueioHorario> listarBloqueiosPorBarbeiro(int idBarbeiro) throws SQLException {
        String sql = "SELECT bh.*, b.nome_Barbeiro "
                   + "FROM Bloqueio_Horario bh "
                   + "INNER JOIN Barbeiro b ON bh.barbeiro = b.id_Barbeiro "
                   + "WHERE bh.barbeiro = ? "
                   + "ORDER BY bh.data_Bloqueio_Hor, bh.hora_inicio_Bloqueio_Hor";
                   
        List<BloqueioHorario> bloqueios = new ArrayList<>();

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idBarbeiro);
            try (ResultSet resultSet = stmt.executeQuery()) {
                while (resultSet.next()) {
                    bloqueios.add(mapResultSetToBloqueio(resultSet));
                }
            }
        }
        return bloqueios;
    }

    public List<BloqueioHorario> listarBloqueiosPorData(LocalDate data) throws SQLException {
        String sql = "SELECT bh.*, b.nome_Barbeiro "
                   + "FROM Bloqueio_Horario bh "
                   + "INNER JOIN Barbeiro b ON bh.barbeiro = b.id_Barbeiro "
                   + "WHERE bh.data_Bloqueio_Hor = ? "
                   + "ORDER BY bh.hora_inicio_Bloqueio_Hor";
                   
        List<BloqueioHorario> bloqueios = new ArrayList<>();

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(data));
            try (ResultSet resultSet = stmt.executeQuery()) {
                while (resultSet.next()) {
                    bloqueios.add(mapResultSetToBloqueio(resultSet));
                }
            }
        }
        return bloqueios;
    }

    public void atualizarBloqueioHorario(BloqueioHorario bloqueio) throws SQLException {
        String sql = "UPDATE Bloqueio_Horario SET "
                   + "barbeiro = ?, data_Bloqueio_Hor = ?, hora_inicio_Bloqueio_Hor = ?, "
                   + "hora_fim_Bloqueio_Hor = ? "
                   + "WHERE id_Bloqueio_Hor = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, bloqueio.getIdBarbeiro()); 
            if (bloqueio.getDataBloqueioHorario() != null) {
                stmt.setDate(2, java.sql.Date.valueOf(bloqueio.getDataBloqueioHorario()));
            } else {
                stmt.setDate(2, null);
            }
            stmt.setTime(3, java.sql.Time.valueOf(bloqueio.getHoraInicioBloqueioHorario()));
            stmt.setTime(4, java.sql.Time.valueOf(bloqueio.getHoraFimBloqueioHorario()));
            stmt.setInt(5, bloqueio.getIdBloqueioHorario());
            stmt.executeUpdate();
        }
    }

    public void excluirBloqueioHorario(int idBloqueio) throws SQLException {
        String sql = "DELETE FROM Bloqueio_Horario WHERE id_Bloqueio_Hor = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idBloqueio);
            stmt.executeUpdate();
        }
    }
}

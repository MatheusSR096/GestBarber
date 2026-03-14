package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.com.gestaobarbearia.model.Barbeiro;
import br.com.gestaobarbearia.utils.SenhaUtils;
public class BarbeiroDAO {

    private Connection conexao;

    public BarbeiroDAO(Connection conexao) {
        this.conexao = conexao;
    }

    private Barbeiro mapResultSetToBarbeiro(ResultSet resultSet) throws SQLException {
        Barbeiro barbeiro = new Barbeiro();
        barbeiro.setIdBarbeiro(resultSet.getInt("id_Barbeiro"));
        barbeiro.setNomeBarbeiro(resultSet.getString("nome_Barbeiro"));
        barbeiro.setTelefoneBarbeiro(resultSet.getString("telefone_Barbeiro"));
        barbeiro.setEmailBarbeiro(resultSet.getString("email_Barbeiro"));
        barbeiro.setSenhaBarbeiro(resultSet.getString("senha_Barbeiro"));
        java.sql.Date dataAdmissao = resultSet.getDate("data_admissao_Barbeiro");
        if (dataAdmissao != null) {
            barbeiro.setDataAdmissaoBarbeiro(dataAdmissao.toLocalDate());
        }
        barbeiro.setSalarioBaseBarbeiro(resultSet.getFloat("salario_base_Barbeiro"));
        barbeiro.setComissaoPercentualBarbeiro(resultSet.getFloat("comissao_percentual_Barbeiro"));
        barbeiro.setEhDonoBarbeiro(resultSet.getBoolean("eh_dono_Barbeiro"));
        barbeiro.setAtivoBarbeiro(resultSet.getBoolean("ativo_Barbeiro"));
        return barbeiro;
    }

    public void adicionarBarbeiro(Barbeiro barbeiro) throws SQLException {
        String sql = "INSERT INTO Barbeiro "
                + "(nome_Barbeiro, telefone_Barbeiro, email_Barbeiro, senha_Barbeiro, data_admissao_Barbeiro, "
                + "salario_base_Barbeiro, comissao_percentual_Barbeiro, eh_dono_Barbeiro, ativo_Barbeiro, "
                + "created_at_Barbeiro, updated_at_Barbeiro) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, barbeiro.getNomeBarbeiro());
            stmt.setString(2, barbeiro.getTelefoneBarbeiro());
            stmt.setString(3, barbeiro.getEmailBarbeiro());
            String senhaHash = SenhaUtils.gerarHash(barbeiro.getSenhaBarbeiro());
            stmt.setString(4, senhaHash);
            if (barbeiro.getDataAdmissaoBarbeiro() != null) {
                stmt.setDate(5, java.sql.Date.valueOf(barbeiro.getDataAdmissaoBarbeiro()));
            } else {
                stmt.setDate(5, null);
            }
            stmt.setFloat(6, barbeiro.getSalarioBaseBarbeiro());
            stmt.setFloat(7, barbeiro.getComissaoPercentualBarbeiro());
            stmt.setBoolean(8, barbeiro.isEhDonoBarbeiro());
            stmt.setBoolean(9, barbeiro.isAtivoBarbeiro());
            stmt.executeUpdate();
        } catch (Exception e) {
            throw new SQLException("Erro ao criptografar senha", e);
        }
    }

    public Barbeiro buscarBarbeiroPorId(int idBarbeiro) throws SQLException {
        String sql = "SELECT * FROM Barbeiro WHERE id_Barbeiro = ?";
        Barbeiro barbeiro = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idBarbeiro);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    barbeiro = mapResultSetToBarbeiro(resultSet);
                }
            }
        }
        return barbeiro;
    }

    public Barbeiro buscarBarbeiroPorEmail(String email) throws SQLException {
        String sql = "SELECT * FROM Barbeiro WHERE email_Barbeiro = ?";
        Barbeiro barbeiro = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    barbeiro = mapResultSetToBarbeiro(resultSet);
                }
            }
        }
        return barbeiro;
    }

    public Barbeiro validarLogin(String email, String senha) throws SQLException {
        String sql = "SELECT * FROM Barbeiro WHERE email_Barbeiro = ?";
        Barbeiro barbeiro = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    barbeiro = mapResultSetToBarbeiro(resultSet);
                    if (!SenhaUtils.verificarSenha(senha, barbeiro.getSenhaBarbeiro())) {
                        return null;
                    }
                }
            }
        } catch (Exception e) {
            throw new SQLException("Erro ao validar senha", e);
        }
        return barbeiro;
    }

    public void atualizarBarbeiro(Barbeiro barbeiro) throws SQLException {
        String sql = "UPDATE Barbeiro SET "
                + "nome_Barbeiro = ?, "
                + "telefone_Barbeiro = ?, "
                + "email_Barbeiro = ?, "
                + "senha_Barbeiro = COALESCE(?, senha_Barbeiro), "
                + "data_admissao_Barbeiro = ?, "
                + "salario_base_Barbeiro = ?, "
                + "comissao_percentual_Barbeiro = ?, "
                + "eh_dono_Barbeiro = ?, "
                + "ativo_Barbeiro = ?, "
                + "updated_at_Barbeiro = NOW() "
                + "WHERE id_Barbeiro = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            String senha = barbeiro.getSenhaBarbeiro();
            if (senha != null && !senha.trim().isEmpty() && !senha.contains(":")) {
                try {
                    senha = SenhaUtils.gerarHash(senha);
                } catch (Exception e) {
                    throw new SQLException("Erro ao criptografar senha", e);
                }
            }
            stmt.setString(1, barbeiro.getNomeBarbeiro());
            stmt.setString(2, barbeiro.getTelefoneBarbeiro());
            stmt.setString(3, barbeiro.getEmailBarbeiro());
            stmt.setString(4, senha);
            if (barbeiro.getDataAdmissaoBarbeiro() != null) {
                stmt.setDate(5, java.sql.Date.valueOf(barbeiro.getDataAdmissaoBarbeiro()));
            } else {
                stmt.setDate(5, null);
            }
            stmt.setFloat(6, barbeiro.getSalarioBaseBarbeiro());
            stmt.setFloat(7, barbeiro.getComissaoPercentualBarbeiro());
            stmt.setBoolean(8, barbeiro.isEhDonoBarbeiro());
            stmt.setBoolean(9, barbeiro.isAtivoBarbeiro());
            stmt.setInt(10, barbeiro.getIdBarbeiro());
            stmt.executeUpdate();
        }
    }

    public void deletarBarbeiro(int idBarbeiro) throws SQLException {
        String sql = "DELETE FROM Barbeiro WHERE id_Barbeiro = ?";
        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idBarbeiro);
            stmt.executeUpdate();
        }
    }

    public List<Barbeiro> listarTodosBarbeiros() throws SQLException {
        String sql = "SELECT * FROM Barbeiro";
        List<Barbeiro> lista = new ArrayList<>();

        try (PreparedStatement stmt = conexao.prepareStatement(sql);
                ResultSet resultSet = stmt.executeQuery()) {
            while (resultSet.next()) {
                Barbeiro barbeiro = new Barbeiro();
                barbeiro.setIdBarbeiro(resultSet.getInt("id_Barbeiro"));
                barbeiro.setNomeBarbeiro(resultSet.getString("nome_Barbeiro"));
                barbeiro.setTelefoneBarbeiro(resultSet.getString("telefone_Barbeiro"));
                barbeiro.setEmailBarbeiro(resultSet.getString("email_Barbeiro"));
                barbeiro.setSenhaBarbeiro(resultSet.getString("senha_Barbeiro"));
                java.sql.Date dataAdmissao = resultSet.getDate("data_admissao_Barbeiro");
                if (dataAdmissao != null) {
                    barbeiro.setDataAdmissaoBarbeiro(dataAdmissao.toLocalDate());
                }
                barbeiro.setSalarioBaseBarbeiro(resultSet.getFloat("salario_base_Barbeiro"));
                barbeiro.setComissaoPercentualBarbeiro(resultSet.getFloat("comissao_percentual_Barbeiro"));
                barbeiro.setEhDonoBarbeiro(resultSet.getBoolean("eh_dono_Barbeiro"));
                barbeiro.setAtivoBarbeiro(resultSet.getBoolean("ativo_Barbeiro"));
                lista.add(barbeiro);
            }
        }
        return lista;
    }
}

package br.com.gestaobarbearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import br.com.gestaobarbearia.model.Cliente;
import br.com.gestaobarbearia.utils.SenhaUtils;
public class ClienteDAO {

    private Connection conexao;

    public ClienteDAO(Connection conexao) {
        this.conexao = conexao;
    }

    private Cliente mapResultSetToCliente(ResultSet resultSet) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(resultSet.getInt("id_Cliente"));
        cliente.setNomeCliente(resultSet.getString("nome_Cliente"));
        cliente.setTelefoneCliente(resultSet.getString("telefone_Cliente"));
        cliente.setEmailCliente(resultSet.getString("email_Cliente"));
        cliente.setSenhaCliente(resultSet.getString("senha_Cliente"));
        cliente.setAtivoCliente(resultSet.getBoolean("ativo_Cliente"));

        Timestamp createdAt = resultSet.getTimestamp("created_at_Cliente");
        if (createdAt != null) {
            cliente.setCreatedAtCliente(createdAt.toLocalDateTime());
        }
        Timestamp updatedAt = resultSet.getTimestamp("updated_at_Cliente");
        if (updatedAt != null) {
            cliente.setUpdatedAtCliente(updatedAt.toLocalDateTime());
        }

        return cliente;
    }

    public int adicionarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO Cliente ("
                + "nome_Cliente, telefone_Cliente, email_Cliente, senha_Cliente, ativo_Cliente, created_at_Cliente, updated_at_Cliente) "
                + "VALUES (?, ?, ?, ?, ?, NOW(), NOW())";

        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, cliente.getNomeCliente());
            stmt.setString(2, cliente.getTelefoneCliente());
            stmt.setString(3, cliente.getEmailCliente());
            String senhaHash = SenhaUtils.gerarHash(cliente.getSenhaCliente());
            stmt.setString(4, senhaHash);
            stmt.setBoolean(5, cliente.isAtivoCliente());
            stmt.executeUpdate();
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (Exception e) {
            throw new SQLException("Erro ao criptografar senha", e);
        }
        return -1;
    }

    public Cliente buscarClientePorId(int idCliente) throws SQLException {
        String sql = "SELECT * FROM Cliente WHERE id_Cliente = ?";
        Cliente cliente = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    cliente = mapResultSetToCliente(resultSet);
                }
            }
        }
        return cliente;
    }

    public List<Cliente> listarClientes() throws SQLException {
        String sql = "SELECT * FROM Cliente ORDER BY nome_Cliente";
        List<Cliente> clientes = new ArrayList<>();

        try (PreparedStatement stmt = conexao.prepareStatement(sql);
                ResultSet resultSet = stmt.executeQuery()) {
            while (resultSet.next()) {
                clientes.add(mapResultSetToCliente(resultSet));
            }
        }
        return clientes;
    }

    public List<Cliente> listarClientesAtivos() throws SQLException {
        String sql = "SELECT * FROM Cliente WHERE ativo_Cliente = true ORDER BY nome_Cliente";
        List<Cliente> clientes = new ArrayList<>();

        try (PreparedStatement stmt = conexao.prepareStatement(sql);
                ResultSet resultSet = stmt.executeQuery()) {
            while (resultSet.next()) {
                clientes.add(mapResultSetToCliente(resultSet));
            }
        }
        return clientes;
    }

    public Cliente buscarClientePorEmail(String email) throws SQLException {
        String sql = "SELECT * FROM Cliente WHERE email_Cliente = ?";
        Cliente cliente = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    cliente = mapResultSetToCliente(resultSet);
                }
            }
        }
        return cliente;
    }

    public Cliente validarLogin(String email, String senha) throws SQLException {
        String sql = "SELECT * FROM Cliente WHERE email_Cliente = ?";
        Cliente cliente = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    cliente = mapResultSetToCliente(resultSet);
                    if (!SenhaUtils.verificarSenha(senha, cliente.getSenhaCliente())) {
                        return null;
                    }
                }
            }
        } catch (Exception e) {
            throw new SQLException("Erro ao validar senha", e);
        }
        return cliente;
    }

    public Cliente buscarClientePorTelefone(String telefone) throws SQLException {
        String sql = "SELECT * FROM Cliente WHERE telefone_Cliente = ?";
        Cliente cliente = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, telefone);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    cliente = mapResultSetToCliente(resultSet);
                }
            }
        }
        return cliente;
    }

    public void atualizarCliente(Cliente cliente) throws SQLException {
        String sql = "UPDATE Cliente SET "
                + "nome_Cliente = ?, telefone_Cliente = ?, email_Cliente = ?, senha_Cliente = COALESCE(?, senha_Cliente), ativo_Cliente = ?, "
                + "updated_at_Cliente = NOW() "
                + "WHERE id_Cliente = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            String senha = cliente.getSenhaCliente();
            if (senha != null && !senha.trim().isEmpty() && !senha.contains(":")) {
                try {
                    senha = SenhaUtils.gerarHash(senha);
                } catch (Exception e) {
                    throw new SQLException("Erro ao criptografar senha", e);
                }
            }
            stmt.setString(1, cliente.getNomeCliente());
            stmt.setString(2, cliente.getTelefoneCliente());
            stmt.setString(3, cliente.getEmailCliente());
            stmt.setString(4, senha);
            stmt.setBoolean(5, cliente.isAtivoCliente());
            stmt.setInt(6, cliente.getIdCliente());
            stmt.executeUpdate();
        }
    }

    public void desativarCliente(int idCliente) throws SQLException {
        String sql = "UPDATE Cliente SET ativo_Cliente = false WHERE id_Cliente = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            stmt.executeUpdate();
        }
    }

    public void excluirCliente(int idCliente) throws SQLException {
        String sql = "DELETE FROM Cliente WHERE id_Cliente = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            stmt.executeUpdate();
        }
    }
}

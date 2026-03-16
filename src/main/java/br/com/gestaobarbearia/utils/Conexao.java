package br.com.gestaobarbearia.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/gestbarber";
    private static final String DEFAULT_USUARIO = "admin1519";
    private static final String DEFAULT_SENHA = "admin1519";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";

    private Conexao() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            String driver = getenvOrProp("DB_DRIVER", DEFAULT_DRIVER);
            String url = getenvOrProp("DB_URL", DEFAULT_URL);
            String usuario = getenvOrProp("DB_USER", DEFAULT_USUARIO);
            String senha = getenvOrProp("DB_PASSWORD", DEFAULT_SENHA);

            Class.forName(driver);
            return DriverManager.getConnection(url, usuario, senha);

        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC não encontrado.");
            throw new SQLException("Falha ao carregar o driver JDBC.", e);
        } catch (SQLException e) {
            System.err.println("Erro ao conectar ao banco de dados: " + e.getMessage());
            throw e;
        }
    }

    private static String getenvOrProp(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            value = System.getProperty(key);
        }
        return (value == null || value.trim().isEmpty()) ? defaultValue : value;
    }
}

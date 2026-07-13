package com.agendamento;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String HOST = "localhost";
    private static final String PORTA = "1433";
    private static final String BANCO = "AgendamentoTerminal";
    private static final String USUARIO = "agendamento_app";

    public static Connection conectar() throws SQLException {
        String senha = System.getenv("DB_PASSWORD");

        if (senha == null || senha.isBlank()) {
            throw new SQLException(
                "Variável de ambiente DB_PASSWORD não foi definida. " +
                "Configure-a antes de rodar a aplicação."
            );
        }

        String url = "jdbc:sqlserver://" + HOST + ":" + PORTA +
                     ";databaseName=" + BANCO +
                     ";encrypt=true;trustServerCertificate=true" +
                     ";user=" + USUARIO +
                     ";password=" + senha;

        return DriverManager.getConnection(url);
    }

    public static void fechar(Connection conexao) {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
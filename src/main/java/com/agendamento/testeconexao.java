package com.agendamento;

import java.sql.Connection;

public class testeconexao {
    public static void main(String[] args) {

        try (Connection conn = Conexao.conectar()) {

            if (conn != null) {
                System.out.println("Conexão OK!");
            }

        } catch (Exception e) {
            System.out.println("Falha na conexão:");
            e.printStackTrace();
        }
    }
}   
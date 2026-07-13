package com.agendamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoDAO {

    public void salvar(Agendamento agendamento) throws SQLException {
        String sql = "INSERT INTO Agendamentos (cliente_id, servico_id, data_hora) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, agendamento.getIdCliente());
            stmt.setInt(2, agendamento.getIdServico());
            stmt.setTimestamp(3, java.sql.Timestamp.valueOf(agendamento.getDataHora()));
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    agendamento.setId(rs.getInt(1));
                }
            }
        }
    }

    public List<Agendamento> listar() throws SQLException {
        String sql = "SELECT id, cliente_id, servico_id, data_hora FROM Agendamentos ORDER BY data_hora";
        List<Agendamento> agendamentos = new ArrayList<>();

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Agendamento agendamento = new Agendamento(
                    rs.getInt("id"),
                    rs.getInt("cliente_id"),
                    rs.getInt("servico_id"),
                    rs.getTimestamp("data_hora").toLocalDateTime()
                );
                agendamentos.add(agendamento);
            }
        }

        return agendamentos;
    }

    // Busca todos os agendamentos de um cliente específico, já unindo com a tabela
    // Servicos para trazer o nome e o preço de cada serviço agendado.
    public List<AgendamentoDetalhado> listarPorCliente(int idCliente) throws SQLException {
        String sql = "SELECT a.data_hora, s.nome, s.preco " +
                     "FROM Agendamentos a " +
                     "JOIN Servicos s ON a.servico_id = s.id " +
                     "WHERE a.cliente_id = ? " +
                     "ORDER BY a.data_hora";

        List<AgendamentoDetalhado> resultado = new ArrayList<>();

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new AgendamentoDetalhado(
                        rs.getTimestamp("data_hora").toLocalDateTime(),
                        rs.getString("nome"),
                        rs.getDouble("preco")
                    ));
                }
            }
        }

        return resultado;
    }

    // Cancela um atendimento inteiro: apaga todos os serviços agendados
    // para aquele cliente naquele horário específico.
    public int cancelarAtendimento(int idCliente, LocalDateTime dataHora) throws SQLException {
        String sql = "DELETE FROM Agendamentos WHERE cliente_id = ? AND data_hora = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            stmt.setTimestamp(2, java.sql.Timestamp.valueOf(dataHora));
            return stmt.executeUpdate(); // retorna quantas linhas (serviços) foram apagadas
        }
    }

    // Verifica se o cliente já tem um agendamento marcado exatamente naquele mesmo horário,
    // para evitar duplicidade acidental de agendamento no mesmo dia/hora.
    public boolean existeAgendamento(int idCliente, LocalDateTime dataHora) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Agendamentos WHERE cliente_id = ? AND data_hora = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            stmt.setTimestamp(2, java.sql.Timestamp.valueOf(dataHora));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}
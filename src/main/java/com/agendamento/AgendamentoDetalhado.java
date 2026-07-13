package com.agendamento;

import java.time.LocalDateTime;

// Classe auxiliar (DTO) que representa um serviço agendado,
// já unindo os dados de Agendamento + Servico numa única linha.
// Usada só para exibição, não é uma tabela do banco.
public class AgendamentoDetalhado {
    private LocalDateTime dataHora;
    private String nomeServico;
    private double precoServico;

    public AgendamentoDetalhado(LocalDateTime dataHora, String nomeServico, double precoServico) {
        this.dataHora = dataHora;
        this.nomeServico = nomeServico;
        this.precoServico = precoServico;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getNomeServico() {
        return nomeServico;
    }

    public double getPrecoServico() {
        return precoServico;
    }
}
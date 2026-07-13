package com.agendamento;

import java.time.LocalDateTime;

public class Agendamento {
    private int id;
    private int idCliente;
    private int idServico;
    private LocalDateTime dataHora;

    public Agendamento(int id, int idCliente, int idServico, LocalDateTime dataHora) {
        this.id = id;
        this.idCliente = idCliente;
        this.idServico = idServico;
        this.dataHora = dataHora;
    }

    public Agendamento(int idCliente, int idServico, LocalDateTime dataHora) {
        this(0, idCliente, idServico, dataHora);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdServico() {
        return idServico;
    }

    public void setIdServico(int idServico) {
        this.idServico = idServico;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }
}

package com.agendamento;

import com.agendamento.Cliente;
import com.agendamento.Servico;
import com.agendamento.Agendamento;

import java.time.LocalDateTime;

public class testes {
  public static void main(String[] args) {
        Cliente cliente = new Cliente(
            1,
            "Gabriel",
            "(18)991234567",
            "gabriel@gmail.com"
        );
        
        System.out.println(cliente.getNome());

        Servico servico = new Servico(
            1,
             "Volume Brasileiro", 
             170.00
            );
        System.out.println(servico.getNome());

        Agendamento agendamento = new Agendamento(
            1,
            1,
            1,
            LocalDateTime.of(2026, 6, 20, 14, 30)
        );

        System.out.println("Agendamento criado com sucesso!");
    }
}


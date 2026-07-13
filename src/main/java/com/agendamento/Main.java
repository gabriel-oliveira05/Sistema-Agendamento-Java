package com.agendamento;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        ClienteDAO clienteDAO = new ClienteDAO();
        ServicoDAO servicoDAO = new ServicoDAO();
        AgendamentoDAO agendamentoDAO = new AgendamentoDAO();

        int opcao;

        do {
            System.out.println("=================================");
            System.out.println("|    SISTEMA DE AGENDAMENTO     |");
            System.out.println("=================================");
            System.out.println("[1]- Cadastrar Cliente");
            System.out.println("[2]- Listar Clientes");
            System.out.println("[3]- Ver Serviços Disponíveis");
            System.out.println("[4]- Agendar Horrio");
            System.out.println("[5]- Cancelar Agendamento");
            System.out.println("[0]- Sair");
            System.out.println("=================================");
            opcao = lerInteiro(sc, "\n Escolha uma opção: ");

            switch (opcao) {
                case 1 -> {
                    System.out.print("\nNome:");
                    String nome = sc.nextLine();

                    System.out.print("\nTelefone:");
                    String telefone = sc.nextLine();

                    System.out.print("\nE-mail:");
                    String email = sc.nextLine();

                    Cliente cliente = new Cliente(nome, telefone, email);
                    try {
                        clienteDAO.salvar(cliente);
                        System.out.println("\nCliente cadastrado no banco com ID: " + cliente.getId());
                    } catch (SQLException e) {
                        System.out.println("\nErro ao salvar cliente no banco: " + e.getMessage());
                    }
                }

                case 2 -> {
                    System.out.println("\n========== LISTA DE CLIENTES ==========");
                    try {
                        var clientes = clienteDAO.listar();
                        if (clientes.isEmpty()) {
                            System.out.println("\nNenhum Cliente Cadastrado!");
                        } else {
                            for (Cliente c : clientes) {
                                System.out.println("\nID: " + c.getId());
                                System.out.println("Nome: " + c.getNome());
                                System.out.println("Telefone: " + c.getTelefone());
                                System.out.println("Email: " + c.getEmail());

                                // Busca os agendamentos desse cliente (já com nome e preço do serviço)
                                List<AgendamentoDetalhado> detalhes = agendamentoDAO.listarPorCliente(c.getId());

                                if (detalhes.isEmpty()) {
                                    System.out.println("\nNenhum agendamento para este cliente.");
                                } else {
                                    // Agrupa por data/hora, já que um mesmo atendimento pode ter vários serviços
                                    Map<LocalDateTime, List<AgendamentoDetalhado>> porHorario = new LinkedHashMap<>();
                                    for (AgendamentoDetalhado d : detalhes) {
                                        porHorario.computeIfAbsent(d.getDataHora(), k -> new ArrayList<>()).add(d);
                                    }

                                    for (var entrada : porHorario.entrySet()) {
                                        LocalDateTime dataHora = entrada.getKey();
                                        List<AgendamentoDetalhado> servicosDoAtendimento = entrada.getValue();

                                        System.out.println("\n  Atendimento em: " + dataHora.format(FORMATO_DATA_HORA));
                                        double total = 0;
                                        for (AgendamentoDetalhado s : servicosDoAtendimento) {
                                            System.out.println("    - " + s.getNomeServico() + " (R$ " + s.getPrecoServico() + ")");
                                            total += s.getPrecoServico();
                                        }
                                        System.out.println("  Total do atendimento: R$ " + total);
                                    }
                                }

                                System.out.println("===================================");
                            }
                        }
                    } catch (SQLException e) {
                        System.out.println("\nErro ao carregar clientes: " + e.getMessage());
                    }
                }

                // Case 3 agora SÓ EXIBE o cardápio de serviços já cadastrado no banco,
                // agrupado por categoria. Não insere nada novo aqui, evitando duplicação.
                case 3 -> {
                    try {
                        var servicos = servicoDAO.listar();
                        if (servicos.isEmpty()) {
                            System.out.println("\nNenhum serviço cadastrado ainda.");
                            System.out.println("Cadastre o cardápio de serviços diretamente no banco de dados.");
                            break;
                        }

                        // Nomes que pertencem à categoria "Aplicação de Cílios"
                        List<String> categoriaCilios = List.of(
                            "Volume Ombrê", "Volume Brasileiro", "Volume Power",
                            "Manutenção de Cílios", "Remoção"
                        );
                        // Nomes que pertencem à categoria "Sobrancelha"
                        List<String> categoriaSobrancelha = List.of(
                            "Design de Sobrancelha", "Design com Henna"
                        );

                        System.out.println("\n-----------------------");
                        System.out.println("  APLICAÇÃO DE CÍLIOS  ");
                        System.out.println("-----------------------");
                        for (Servico s : servicos) {
                            if (categoriaCilios.contains(s.getNome())) {
                                System.out.println("[" + s.getId() + "]- " + s.getNome() + " (R$ " + s.getPreco() + ")");
                            }
                        }

                        System.out.println("\n---------------");
                        System.out.println("  SOBRANCELHA  ");
                        System.out.println("---------------");
                        for (Servico s : servicos) {
                            if (categoriaSobrancelha.contains(s.getNome())) {
                                System.out.println("[" + s.getId() + "]- " + s.getNome() + " (R$ " + s.getPreco() + ")");
                            }
                        }

                        // Mostra também qualquer serviço que não se encaixe nas categorias acima
                        boolean temOutros = false;
                        StringBuilder outrosBuffer = new StringBuilder();
                        for (Servico s : servicos) {
                            if (!categoriaCilios.contains(s.getNome()) && !categoriaSobrancelha.contains(s.getNome())) {
                                outrosBuffer.append("[").append(s.getId()).append("]- ")
                                        .append(s.getNome()).append(" (R$ ").append(s.getPreco()).append(")\n");
                                temOutros = true;
                            }
                        }
                        if (temOutros) {
                            System.out.println("\n---------------");
                            System.out.println("  OUTROS  ");
                            System.out.println("---------------");
                            System.out.print(outrosBuffer);
                        }

                    } catch (SQLException e) {
                        System.out.println("\nErro ao carregar serviços: " + e.getMessage());
                    }
                }

                case 4 -> {
                    System.out.println("\n========== AGENDAR HORÁRIO ==========");
                    try {
                        var clientes = clienteDAO.listar();
                        var servicos = servicoDAO.listar();

                        if (clientes.isEmpty()) {
                            System.out.println("\nNenhum cliente cadastrado. Cadastre um cliente primeiro.");
                            break;
                        }
                        if (servicos.isEmpty()) {
                            System.out.println("\nNenhum serviço cadastrado. Cadastre o cardápio no banco primeiro.");
                            break;
                        }

                        System.out.println("\nClientes disponíveis:");
                        for (Cliente c : clientes) {
                            System.out.println(c.getId() + " - " + c.getNome());
                        }

                        // ===== VALIDAÇÃO E CONFIRMAÇÃO DO CLIENTE =====
                        Cliente clienteEscolhido = null;
                        int clienteId;

                        while (true) {
                            clienteId = lerInteiro(sc, "\nDigite o ID do cliente: ");
                            clienteEscolhido = clienteDAO.buscarPorId(clienteId);

                            if (clienteEscolhido == null) {
                                System.out.println("\n⚠ ID " + clienteId + " não encontrado. Digite um ID válido.");
                                continue;
                            }

                            System.out.print("\nEsse ID pertence a: " + clienteEscolhido.getNome()
                                    + ". É esse o cliente? (S/N): ");
                            String confirmacaoCliente = sc.nextLine().trim().toUpperCase();

                            if (confirmacaoCliente.equals("S")) {
                                break;
                            } else {
                                System.out.println("\nOk, digite o ID correto.");
                            }
                        }
                        // ===== FIM DA VALIDAÇÃO DO CLIENTE =====

                        System.out.println("\nServiços disponíveis:");
                        for (Servico s : servicos) {
                            System.out.println(s.getId() + " - " + s.getNome() + " (R$ " + s.getPreco() + ")");
                        }

                        // ===== VALIDAÇÃO DOS SERVIÇOS ESCOLHIDOS =====
                        List<Integer> servicoIds = new ArrayList<>();

                        while (servicoIds.isEmpty()) {
                            System.out.print("\nDigite o(s) ID(s) do(s) serviço(s), separados por vírgula (ex: 1,3,5): ");
                            String entradaServicos = sc.nextLine().trim();

                            for (String parte : entradaServicos.split(",")) {
                                parte = parte.trim();
                                if (parte.isEmpty()) {
                                    continue;
                                }

                                try {
                                    int idServicoDigitado = Integer.parseInt(parte);
                                    Servico servicoValido = servicoDAO.buscarPorId(idServicoDigitado);

                                    if (servicoValido == null) {
                                        System.out.println("\n⚠ Serviço com ID " + idServicoDigitado + " não existe. Ignorado.");
                                    } else {
                                        servicoIds.add(idServicoDigitado);
                                    }
                                } catch (NumberFormatException e) {
                                    System.out.println("\n⚠ Valor inválido ignorado: " + parte);
                                }
                            }

                            if (servicoIds.isEmpty()) {
                                System.out.println("\nNenhum serviço válido informado. Tente novamente.");
                            }
                        }
                        // ===== FIM DA VALIDAÇÃO DOS SERVIÇOS =====

                        int ano = lerInteiro(sc, "\nAno: ");
                        int mes = lerInteiro(sc, "Mês: ");
                        int dia = lerInteiro(sc, "Dia: ");
                        int hora = lerInteiro(sc, "Hora: ");
                        int minuto = lerInteiro(sc, "Minuto: ");

                        LocalDateTime dataHora;
                        try {
                            dataHora = LocalDateTime.of(ano, mes, dia, hora, minuto);
                        } catch (Exception e) {
                            System.out.println("\n⚠ Data ou hora inválida: " + e.getMessage());
                            break;
                        }

                        // Evita agendar o mesmo cliente duas vezes no mesmo horário
                        if (agendamentoDAO.existeAgendamento(clienteId, dataHora)) {
                            System.out.println("\n⚠ Este cliente já possui um agendamento nesse horário!");
                            break;
                        }

                        for (int servicoId : servicoIds) {
                            Agendamento agendamento = new Agendamento(clienteId, servicoId, dataHora);
                            agendamentoDAO.salvar(agendamento);
                            System.out.println("\nAgendamento salvo com sucesso! ID: " + agendamento.getId()
                                    + " | Serviço ID: " + servicoId);
                        }

                        System.out.println("\nTodos os serviços foram agendados para " + clienteEscolhido.getNome()
                                + " em " + dataHora.format(FORMATO_DATA_HORA));

                    } catch (SQLException e) {
                        System.out.println("\nErro ao agendar: " + e.getMessage());
                    }
                }

                case 5 -> {
                    System.out.println("\n========== CANCELAR AGENDAMENTO ==========");
                    try {
                        var clientes = clienteDAO.listar();
                        if (clientes.isEmpty()) {
                            System.out.println("\nNenhum cliente cadastrado.");
                            break;
                        }

                        System.out.println("\nClientes disponíveis:");
                        for (Cliente c : clientes) {
                            System.out.println(c.getId() + " - " + c.getNome());
                        }

                        // ===== VALIDAÇÃO E CONFIRMAÇÃO DO CLIENTE =====
                        Cliente clienteEscolhido = null;
                        int clienteId;

                        while (true) {
                            clienteId = lerInteiro(sc, "\nDigite o ID do cliente: ");
                            clienteEscolhido = clienteDAO.buscarPorId(clienteId);

                            if (clienteEscolhido == null) {
                                System.out.println("\n⚠ ID " + clienteId + " não encontrado. Digite um ID válido.");
                                continue;
                            }

                            System.out.print("\nEsse ID pertence a: " + clienteEscolhido.getNome()
                                    + ". É esse o cliente? (S/N): ");
                            String confirmacaoCliente = sc.nextLine().trim().toUpperCase();

                            if (confirmacaoCliente.equals("S")) {
                                break;
                            } else {
                                System.out.println("\nOk, digite o ID correto.");
                            }
                        }
                        // ===== FIM DA VALIDAÇÃO DO CLIENTE =====

                        List<AgendamentoDetalhado> detalhes = agendamentoDAO.listarPorCliente(clienteId);

                        if (detalhes.isEmpty()) {
                            System.out.println("\nEste cliente não possui nenhum agendamento.");
                            break;
                        }

                        // Agrupa por data/hora, igual fazemos na listagem
                        Map<LocalDateTime, List<AgendamentoDetalhado>> porHorario = new LinkedHashMap<>();
                        for (AgendamentoDetalhado d : detalhes) {
                            porHorario.computeIfAbsent(d.getDataHora(), k -> new ArrayList<>()).add(d);
                        }

                        // Transforma em lista indexada para o usuário escolher por número
                        List<LocalDateTime> horariosDisponiveis = new ArrayList<>(porHorario.keySet());

                        System.out.println("\nAtendimentos de " + clienteEscolhido.getNome() + ":");
                        for (int i = 0; i < horariosDisponiveis.size(); i++) {
                            LocalDateTime dataHora = horariosDisponiveis.get(i);
                            List<AgendamentoDetalhado> servicosDoAtendimento = porHorario.get(dataHora);

                            double total = 0;
                            StringBuilder nomesServicos = new StringBuilder();
                            for (AgendamentoDetalhado s : servicosDoAtendimento) {
                                nomesServicos.append(s.getNomeServico()).append(", ");
                                total += s.getPrecoServico();
                            }
                            if (nomesServicos.length() > 0) {
                                nomesServicos.setLength(nomesServicos.length() - 2); // remove última vírgula
                            }

                            System.out.println("[" + (i + 1) + "] " + dataHora.format(FORMATO_DATA_HORA)
                                    + " - " + nomesServicos + " (Total: R$ " + total + ")");
                        }

                        int escolha = lerInteiro(sc, "\nDigite o número do atendimento que deseja cancelar (0 para voltar): ");

                        if (escolha == 0) {
                            System.out.println("\nCancelamento abortado.");
                            break;
                        }

                        if (escolha < 1 || escolha > horariosDisponiveis.size()) {
                            System.out.println("\n⚠ Opção inválida.");
                            break;
                        }

                        LocalDateTime dataHoraEscolhida = horariosDisponiveis.get(escolha - 1);

                        System.out.print("\nTem certeza que deseja cancelar o atendimento de "
                                + clienteEscolhido.getNome() + " em " + dataHoraEscolhida.format(FORMATO_DATA_HORA)
                                + "? (S/N): ");
                        String confirmacaoFinal = sc.nextLine().trim().toUpperCase();

                        if (confirmacaoFinal.equals("S")) {
                            int linhasApagadas = agendamentoDAO.cancelarAtendimento(clienteId, dataHoraEscolhida);
                            System.out.println("\nAtendimento cancelado com sucesso! (" + linhasApagadas + " serviço(s) removido(s))");
                        } else {
                            System.out.println("\nCancelamento abortado.");
                        }

                    } catch (SQLException e) {
                        System.out.println("\nErro ao cancelar agendamento: " + e.getMessage());
                    }
                }

                case 0 -> System.out.println("\nSaindo...");

                default -> System.out.println("\nOpção invalida");
            }

        } while (opcao != 0);

        sc.close();
    }

    private static int lerInteiro(Scanner sc, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = sc.nextLine().trim();
            if (linha.isEmpty()) {
                continue;
            }
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.println("\nEntrada inválida. Digite um número inteiro válido.");
            }
        }
    }
}
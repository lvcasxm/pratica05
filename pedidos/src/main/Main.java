package main;

import enums.StatusPedido;
import exceptions.PedidoInvalidoException;
import exceptions.ValorInvalidoException;
import interfaces.Entregavel;
import model.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static List<Pedido> pedidos = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int opcao;
        do {
            exibirMenu();
            opcao = lerInteiro("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> cadastrarPedido();
                case 2 -> alterarStatus();
                case 3 -> processarTodos();
                case 4 -> removerCancelados();
                case 5 -> exibirPedidos();
                case 6 -> exibirEntregaveis();
                case 7 -> System.out.println("\nSistema encerrado. Até logo!");
                default -> System.out.println("\nOpção inválida. Tente novamente.");
            }
        } while (opcao != 7);
    }

    private static void exibirMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║     SISTEMA GERENCIADOR DE PEDIDOS   ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. Cadastrar pedido                 ║");
        System.out.println("║  2. Alterar status de um pedido      ║");
        System.out.println("║  3. Processar todos os pedidos       ║");
        System.out.println("║  4. Remover pedidos cancelados       ║");
        System.out.println("║  5. Exibir lista de pedidos          ║");
        System.out.println("║  6. Exibir pedidos entregáveis       ║");
        System.out.println("║  7. Encerrar                         ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    // ─── 1. Cadastrar pedido ────────────────────────────────────────────────────

    private static void cadastrarPedido() {
        System.out.println("\n--- CADASTRAR PEDIDO ---");
        System.out.println("Tipo de pedido:");
        System.out.println("  1. Eletrônico");
        System.out.println("  2. Roupa");
        System.out.println("  3. Alimento");
        int tipo = lerInteiro("Escolha o tipo: ");

        System.out.print("Nome do cliente: ");
        String nome = scanner.nextLine().trim();

        double valor = lerDouble("Valor do pedido (R$): ");

        try {
            Pedido pedido = switch (tipo) {
                case 1 -> new PedidoEletronico(nome, valor);
                case 2 -> new PedidoRoupa(nome, valor);
                case 3 -> new PedidoAlimento(nome, valor);
                default -> throw new IllegalArgumentException("Tipo de pedido inválido.");
            };
            pedidos.add(pedido);
            System.out.println("\n✔ Pedido cadastrado com sucesso!");
            System.out.println(pedido);
        } catch (ValorInvalidoException e) {
            System.out.println("\n✘ Erro ao cadastrar pedido: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("\n✘ " + e.getMessage());
        }
    }

    // ─── 2. Alterar status ──────────────────────────────────────────────────────

    private static void alterarStatus() {
        System.out.println("\n--- ALTERAR STATUS DO PEDIDO ---");
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido cadastrado.");
            return;
        }

        exibirTodosPedidos();
        int id = lerInteiro("Informe o ID do pedido: ");
        Pedido pedido = buscarPorId(id);
        if (pedido == null) {
            System.out.println("✘ Pedido #" + id + " não encontrado.");
            return;
        }

        System.out.println("Novo status:");
        StatusPedido[] statuses = StatusPedido.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, statuses[i]);
        }
        int escolha = lerInteiro("Escolha: ");
        if (escolha < 1 || escolha > statuses.length) {
            System.out.println("✘ Opção inválida.");
            return;
        }

        try {
            pedido.alterarStatus(statuses[escolha - 1]);
        } catch (PedidoInvalidoException e) {
            System.out.println("\n✘ Erro: " + e.getMessage());
        }
    }

    // ─── 3. Processar todos (usando Iterator) ───────────────────────────────────

    private static void processarTodos() {
        System.out.println("\n--- PROCESSAR TODOS OS PEDIDOS ---");
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido cadastrado.");
            return;
        }

        Iterator<Pedido> iterator = pedidos.iterator();
        int processados = 0;
        while (iterator.hasNext()) {
            Pedido pedido = iterator.next();
            try {
                pedido.processarPedido();
                processados++;
            } catch (PedidoInvalidoException e) {
                System.out.println("✘ Pedido #" + pedido.getId() + " ignorado: " + e.getMessage());
            }
        }
        System.out.println("\n✔ Processamento concluído. " + processados + " pedido(s) processado(s).");
    }

    // ─── 4. Remover cancelados (usando Iterator) ────────────────────────────────

    private static void removerCancelados() {
        System.out.println("\n--- REMOVER PEDIDOS CANCELADOS ---");
        int removidos = 0;
        Iterator<Pedido> iterator = pedidos.iterator();
        while (iterator.hasNext()) {
            Pedido pedido = iterator.next();
            if (pedido.getStatus() == StatusPedido.CANCELADO) {
                System.out.println("Removendo pedido #" + pedido.getId() + " - " + pedido.getNomeCliente());
                iterator.remove();
                removidos++;
            }
        }
        if (removidos == 0) {
            System.out.println("Nenhum pedido cancelado encontrado.");
        } else {
            System.out.println("\n✔ " + removidos + " pedido(s) cancelado(s) removido(s).");
        }
    }

    // ─── 5. Exibir pedidos (sem cancelados) ─────────────────────────────────────

    private static void exibirPedidos() {
        System.out.println("\n--- LISTA DE PEDIDOS (exceto cancelados) ---");
        boolean encontrou = false;
        for (Pedido pedido : pedidos) {
            if (pedido.getStatus() != StatusPedido.CANCELADO) {
                System.out.println(pedido);
                encontrou = true;
            }
        }
        if (!encontrou) {
            System.out.println("Nenhum pedido ativo encontrado.");
        }
    }

    // ─── 6. Exibir pedidos entregáveis ──────────────────────────────────────────

    private static void exibirEntregaveis() {
        System.out.println("\n--- PEDIDOS ENTREGÁVEIS ---");
        boolean encontrou = false;
        for (Pedido pedido : pedidos) {
            if (pedido instanceof Entregavel entregavel) {
                System.out.println(pedido);
                System.out.printf("   → Frete: R$ %.2f%n", entregavel.calcularFrete());
                encontrou = true;
            }
        }
        if (!encontrou) {
            System.out.println("Nenhum pedido entregável encontrado.");
        }
    }

    // ─── Auxiliares ─────────────────────────────────────────────────────────────

    private static void exibirTodosPedidos() {
        for (Pedido pedido : pedidos) {
            System.out.println(pedido);
        }
    }

    private static Pedido buscarPorId(int id) {
        for (Pedido p : pedidos) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    private static int lerInteiro(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("✘ Entrada inválida. Digite um número inteiro.");
            }
        }
    }

    private static double lerDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double valor = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("✘ Entrada inválida. Digite um valor numérico.");
            }
        }
    }
}

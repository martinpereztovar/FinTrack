package app;

import controller.FinTracker;
import model.Transacao;
import exceptions.EntradaInvalidaException;
import exceptions.TransacaoNaoEncontradaException;
import utils.Formatador;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private static final FinTracker finTracker = new FinTracker();

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        int opcao;
        do {
            exibirMenu();
            opcao = lerOpcao();
            switch (opcao) {
                case 1 -> adicionarTransacao(false);
                case 2 -> adicionarTransacao(true);
                case 3 -> listarTransacoes(finTracker.listarTransacoes(), "Todas as transações");
                case 4 -> listarTransacoesPorTipo();
                case 5 -> mostrarSaldo();
                case 6 -> removerTransacao();
                case 7 -> System.out.println("Saindo do FinTrack. Até logo!");
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
        } while (opcao != 7);
        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("\n===== FINTRACK - SEU CONTROLE FINANCEIRO =====");
        System.out.println("1. Adicionar nova transação");
        System.out.println("2. Adicionar transação mensal (recorrente)");
        System.out.println("3. Listar transações");
        System.out.println("4. Listar por tipo (receitas/despesas)");
        System.out.println("5. Mostrar saldo atual");
        System.out.println("6. Remover transação");
        System.out.println("7. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static int lerOpcao() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void adicionarTransacao(boolean mensal) {
        try {
            System.out.print("Descrição: ");
            String descricao = scanner.nextLine();

            System.out.print("Valor: ");
            double valor = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));

            System.out.print("É uma receita? (S/N): ");
            boolean ehReceita = scanner.nextLine().trim().equalsIgnoreCase("S");

            LocalDate data = LocalDate.now();
            Transacao transacao;

            if (mensal) {
                System.out.print("Dia do mês em que se repete (1-31): ");
                int diaDoMes = Integer.parseInt(scanner.nextLine().trim());
                transacao = finTracker.adicionarTransacaoMensal(descricao, valor, ehReceita, data, diaDoMes);
            } else {
                transacao = finTracker.adicionarTransacao(descricao, valor, ehReceita, data);
            }

            System.out.println("Transação adicionada com sucesso: " + transacao);
        } catch (NumberFormatException e) {
            System.out.println("Erro: valor numérico inválido.");
        } catch (EntradaInvalidaException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void listarTransacoes(List<Transacao> transacoes, String titulo) {
        System.out.println("\n--- " + titulo + " ---");
        if (transacoes.isEmpty()) {
            System.out.println("Nenhuma transação encontrada.");
            return;
        }
        for (Transacao t : transacoes) {
            System.out.println(t);
        }
    }

    private static void listarTransacoesPorTipo() {
        System.out.print("Ver (1) Receitas ou (2) Despesas? ");
        String opcao = scanner.nextLine().trim();
        boolean ehReceita = opcao.equals("1");
        listarTransacoes(finTracker.listarPorTipo(ehReceita), ehReceita ? "Receitas" : "Despesas");
    }

    private static void mostrarSaldo() {
        double saldo = finTracker.calcularSaldoTotal();
        System.out.println("\nSaldo atual: " + Formatador.formatarValor(saldo));
    }

    private static void removerTransacao() {
        try {
            System.out.print("ID da transação a remover: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            finTracker.removerTransacao(id);
            System.out.println("Transação removida com sucesso!");
        } catch (NumberFormatException e) {
            System.out.println("Erro: ID inválido.");
        } catch (TransacaoNaoEncontradaException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}

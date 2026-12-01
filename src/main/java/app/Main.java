package app;

import controller.TaskManager;
import exceptions.TarefaInvalidaException;
import java.util.List;
import java.util.Scanner;
import model.Tarefa;
import model.TarefaPrioritaria;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TaskManager manager = new TaskManager();
        int opcao = 0;

        do {
            System.out.println("\n===== GERENCIADOR DE TAREFAS =====");
            System.out.println("1. Criar nova tarefa");
            System.out.println("2. Listar tarefas");
            System.out.println("3. Marcar tarefa como concluida");
            System.out.println("4. Remover tarefa");
            System.out.println("5. Sair");
            System.out.print("Escolha uma opcao: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Por favor, digite um número válido.");
                scanner.next(); 
                continue;
            }

            opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {
                case 1:
                    System.out.print("Digite o título da tarefa: ");
                    String titulo = scanner.nextLine();
                    System.out.print("Digite a descrição da tarefa: ");
                    String descricao = scanner.nextLine();
                    
                    System.out.println("Tipo de tarefa: [1] Comum | [2] Prioritária");
                    System.out.print("Escolha o tipo: ");
                    int tipo = scanner.nextInt();
                    scanner.nextLine();
                    
                    Tarefa novaTarefa;
                    if (tipo == 2) {
                        System.out.print("Digite a prioridade (Alta/Média/Baixa): ");
                        String prioridade = scanner.nextLine();
                        novaTarefa = new TarefaPrioritaria(titulo, descricao, prioridade);
                    } else {
                        novaTarefa = new Tarefa(titulo, descricao);
                    }
                    
                    manager.adicionarTarefa(novaTarefa);
                    System.out.println("Tarefa '" + novaTarefa.getTitulo() + "' adicionada com sucesso!");
                    break;

                case 2:
                    exibirTarefas(manager.getTarefas());
                    break;

                case 3:
                    exibirTarefas(manager.getTarefas());
                    System.out.print("Digite o número da tarefa que deseja concluir: ");
                    if (scanner.hasNextInt()) {
                        int idxConcluir = scanner.nextInt();
                        try {
                            Tarefa concluida = manager.concluirTarefa(idxConcluir);
                            System.out.println("Tarefa '" + concluida.getTitulo() + "' marcada como concluída!");
                        } catch (TarefaInvalidaException e) {
                            System.err.println("Erro de Operação: " + e.getMessage());
                        }
                    } else {
                        System.out.println("Por favor, insira um número inteiro.");
                    }
                    scanner.nextLine(); 
                    break;

                case 4:
                    exibirTarefas(manager.getTarefas());
                    System.out.print("Digite o número da tarefa que deseja remover: ");
                    if (scanner.hasNextInt()) {
                        int idxRemover = scanner.nextInt();
                        try {
                            Tarefa removida = manager.removerTarefa(idxRemover);
                            System.out.println("Tarefa '" + removida.getTitulo() + "' removida com sucesso!");
                        } catch (TarefaInvalidaException e) {
                            System.err.println("Erro de Operação: " + e.getMessage());
                        }
                    } else {
                        System.out.println("Por favor, insira um número inteiro.");
                    }
                    scanner.nextLine(); 
                    break;

                case 5:
                    System.out.println("Saindo do sistema... Até logo!");
                    break;

                default:
                    System.out.println("Opção inválida! Escolha uma opção de 1 a 5.");
                    break;
            }

        } while (opcao != 5);

        scanner.close();
    }

    // Método auxiliar estático para centralizar a renderização da lista na apresentação
    private static void exibirTarefas(List<Tarefa> tarefas) {
        if (tarefas.isEmpty()) {
            System.out.println("Nenhuma tarefa cadastrada até o momento.");
            return;
        }
        System.out.println("\n--- LISTA DE TAREFAS ---");
        for (int i = 0; i < tarefas.size(); i++) {
            System.out.println((i + 1) + ". " + tarefas.get(i));
        }
    }
}
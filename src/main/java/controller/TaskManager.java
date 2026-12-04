package controller;

import exceptions.TarefaInvalidaException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Tarefa;

public class TaskManager {
    private List<Tarefa> listaDeTarefas;

    public TaskManager() {
        this.listaDeTarefas = new ArrayList<>();
    }

    public void adicionarTarefa(Tarefa tarefa) {
        if (tarefa == null) {
            throw new IllegalArgumentException(
                "A tarefa não pode ser nula."
            );
        }

        listaDeTarefas.add(tarefa);
    }

    // Retorna uma visão imutável da lista para proteger o encapsulamento
    public List<Tarefa> getTarefas() {
        return Collections.unmodifiableList(listaDeTarefas);
    }

    public Tarefa concluirTarefa(int indice) throws TarefaInvalidaException {
        int indiceReal = indice - 1;
        
        if (!validarIndice(indiceReal)) {
            throw new TarefaInvalidaException("O número de tarefa " + indice + " não existe na lista!");
        }
        
        Tarefa tarefa = listaDeTarefas.get(indiceReal);
        tarefa.setConcluida(true);
        return tarefa; // Retorna a tarefa alterada para a camada de apresentação tratar a confirmação
    }

    public Tarefa removerTarefa(int indice) throws TarefaInvalidaException {
        int indiceReal = indice - 1;
        
        if (!validarIndice(indiceReal)) {
            throw new TarefaInvalidaException("Não foi possível remover: o número " + indice + " é inválido!");
        }
        
        return listaDeTarefas.remove(indiceReal); // Retorna a tarefa removida
    }

    private boolean validarIndice(int indice) {
        return indice >= 0 && indice < listaDeTarefas.size();
    }
}
package controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Tarefa;

public class GerenciadorTarefas<T extends Tarefa> {

    private final List<T> tarefas;

    public GerenciadorTarefas() {
        this.tarefas = new ArrayList<>();
    }

    public void adicionar(T tarefa) {

        if (tarefa == null) {
            throw new IllegalArgumentException(
                    "A tarefa não pode ser nula."
            );
        }

        tarefas.add(tarefa);
    }

    public List<T> listar() {
        return Collections.unmodifiableList(tarefas);
    }

    public void importar(List<? extends T> origem) {

        if (origem == null) {
            throw new IllegalArgumentException(
                    "A lista de origem não pode ser nula."
            );
        }

        // 1. Criamos uma cópia defensiva.
        List<? extends T> copia = new ArrayList<>(origem);

        // 2. Validamos todos os elementos antes de modificar o gerenciador.
        for (T tarefa : copia) {
            if (tarefa == null) {
                throw new IllegalArgumentException(
                        "A lista não pode conter tarefas nulas."
                );
            }
        }

        // 3. Somente após a validação completa, realizamos a importação.
        for (T tarefa : copia) {
            adicionar(tarefa);
        }
    }

    public void exportarPara(List<? super T> destino) {

        if (destino == null) {
            throw new IllegalArgumentException(
                    "A lista de destino não pode ser nula."
            );
        }

        destino.addAll(tarefas);
    }

    public static int contarElementos(List<?> lista) {

        if (lista == null) {
            throw new IllegalArgumentException(
                    "A lista não pode ser nula."
            );
        }

        return lista.size();
    }
}

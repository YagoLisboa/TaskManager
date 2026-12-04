package controller;

import exceptions.TarefaInvalidaException;
import model.Tarefa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskManagerTest {

    private TaskManager taskManager;

    @BeforeEach
    void setUp() {
        taskManager = new TaskManager();
    }

    @Test
    void deveIniciarComListaVazia() {
        assertTrue(taskManager.getTarefas().isEmpty());
    }

    @Test
    void deveAdicionarTarefa() {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        taskManager.adicionarTarefa(tarefa);

        assertEquals(1, taskManager.getTarefas().size());
        assertSame(tarefa, taskManager.getTarefas().get(0));
    }

    @Test
    void deveRejeitarAdicaoDeTarefaNula() {
        assertThrows(
                IllegalArgumentException.class,
                () -> taskManager.adicionarTarefa(null)
        );

        assertTrue(taskManager.getTarefas().isEmpty());
    }

    @Test
    void deveRetornarListaImutavel() {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        taskManager.adicionarTarefa(tarefa);

        assertThrows(
                UnsupportedOperationException.class,
                () -> taskManager.getTarefas().clear()
        );
    }

    @Test
    void deveConcluirTarefaPeloIndice() throws TarefaInvalidaException {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        taskManager.adicionarTarefa(tarefa);

        Tarefa resultado = taskManager.concluirTarefa(1);

        assertSame(tarefa, resultado);
        assertTrue(tarefa.isConcluida());
    }

    @Test
    void deveRejeitarIndiceInvalidoAoConcluir() {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        taskManager.adicionarTarefa(tarefa);

        assertThrows(
                TarefaInvalidaException.class,
                () -> taskManager.concluirTarefa(0)
        );

        assertFalse(tarefa.isConcluida());
    }

    @Test
    void deveRemoverTarefaPeloIndice() throws TarefaInvalidaException {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        taskManager.adicionarTarefa(tarefa);

        Tarefa removida = taskManager.removerTarefa(1);

        assertSame(tarefa, removida);
        assertTrue(taskManager.getTarefas().isEmpty());
    }

    @Test
    void deveRejeitarIndiceInvalidoAoRemover() {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        taskManager.adicionarTarefa(tarefa);

        assertThrows(
                TarefaInvalidaException.class,
                () -> taskManager.removerTarefa(2)
        );

        assertEquals(1, taskManager.getTarefas().size());
    }
}

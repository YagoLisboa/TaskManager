package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TarefaTest {

    @Test
    void deveRejeitarTituloNulo() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Tarefa(null, "Descrição")
        );
    }

    @Test
    void deveRejeitarTituloVazio() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Tarefa("", "Descrição")
        );
    }

    @Test
    void deveRejeitarTituloComApenasEspacos() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Tarefa("   ", "Descrição")
        );
    }

    @Test
    void deveRemoverEspacosExcedentesDoTitulo() {
        Tarefa tarefa = new Tarefa("  Estudar Java  ", "Praticar TDD");

        assertEquals("Estudar Java", tarefa.getTitulo());
    }

    @Test
    void devePermitirDescricaoNula() {
        Tarefa tarefa = new Tarefa("Estudar Java", null);

        assertNull(tarefa.getDescricao());
    }
    
    @Test
    void devePermitirAlteracaoDeTituloValido() {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        tarefa.setTitulo("  Aprender JavaFX  ");

        assertEquals("Aprender JavaFX", tarefa.getTitulo());
    }

    @Test
    void deveRejeitarTituloInvalidoNoSetter() {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        assertThrows(
            IllegalArgumentException.class,
            () -> tarefa.setTitulo("   ")
        );
    }

    @Test
    void deveIniciarComoPendente() {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        assertFalse(tarefa.isConcluida());
    }

    @Test
    void devePermitirConcluirTarefa() {
        Tarefa tarefa = new Tarefa("Estudar Java", "TDD");

        tarefa.setConcluida(true);

        assertTrue(tarefa.isConcluida());
    }
}
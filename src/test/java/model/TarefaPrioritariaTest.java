package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TarefaPrioritariaTest {

    @Test
    void deveCriarTarefaComPrioridadeAlta() {
        TarefaPrioritaria tarefa =
                new TarefaPrioritaria("Estudar Java", "TDD", "Alta");

        assertEquals("Alta", tarefa.getPrioridade());
    }

    @Test
    void deveNormalizarPrioridadeIgnorandoMaiusculas() {
        TarefaPrioritaria tarefa =
                new TarefaPrioritaria("Estudar Java", "TDD", "ALTA");

        assertEquals("Alta", tarefa.getPrioridade());
    }

    @Test
    void deveRejeitarPrioridadeInvalida() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TarefaPrioritaria(
                        "Estudar Java", "TDD", "Urgente"
                )
        );
    }

    @Test
    void deveRejeitarPrioridadeNula() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TarefaPrioritaria(
                        "Estudar Java", "TDD", null
                )
        );
    }

    @Test
    void deveRejeitarPrioridadeVazia() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TarefaPrioritaria(
                        "Estudar Java", "TDD", "   "
                )
        );
    }

    @Test
    void devePermitirAlteracaoDePrioridadeValida() {
        TarefaPrioritaria tarefa =
                new TarefaPrioritaria("Estudar Java", "TDD", "Baixa");

        tarefa.setPrioridade("MEDIA");

        assertEquals("Média", tarefa.getPrioridade());
    }

    @Test
    void devePreservarPrioridadeAnteriorQuandoNovaForInvalida() {
        TarefaPrioritaria tarefa =
                new TarefaPrioritaria("Estudar Java", "TDD", "Alta");

        assertThrows(
                IllegalArgumentException.class,
                () -> tarefa.setPrioridade("Urgente")
        );

        assertEquals("Alta", tarefa.getPrioridade());
    }

    @Test
    void devePreservarComportamentoDeConclusaoDaClasseBase() {
        TarefaPrioritaria tarefa =
                new TarefaPrioritaria("Estudar Java", "TDD", "Alta");

        tarefa.setConcluida(true);

        assertTrue(tarefa.isConcluida());
        assertTrue(tarefa instanceof Tarefa);
    }

    @Test
    void deveIncluirPrioridadeNaRepresentacaoTextual() {
        TarefaPrioritaria tarefa =
                new TarefaPrioritaria("Estudar Java", "TDD", "Alta");

        assertEquals(
                "[Pendente] Estudar Java - TDD [Prioridade: Alta]",
                tarefa.toString()
        );
    }
}

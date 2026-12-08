package repository;

import database.DatabaseInitializer;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import model.Tarefa;
import model.TarefaPrioritaria;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SqliteTarefaRepositoryTest {

    private Connection connection;
    private SqliteTarefaRepository repository;

    @BeforeEach
    void setUp() throws Exception {

        connection = DriverManager.getConnection(
                "jdbc:sqlite::memory:"
        );

        new DatabaseInitializer().initialize(connection);

        repository = new SqliteTarefaRepository(connection);
    }

    @AfterEach
    void tearDown() throws Exception {

        if (connection != null) {
            connection.close();
        }
    }

    @Test
    void deveSalvarEListarTarefa() throws Exception {

        Tarefa tarefa =
                new Tarefa("Estudar JavaFX", "Implementar interface");

        repository.salvar(tarefa);

        List<Tarefa> tarefas = repository.listarTodos();

        assertEquals(1, tarefas.size());
        assertEquals("Estudar JavaFX", tarefas.get(0).getTitulo());
        assertEquals(
                "Implementar interface",
                tarefas.get(0).getDescricao()
        );
        assertFalse(tarefas.get(0).isConcluida());
    }

    @Test
    void deveSalvarERecuperarTarefaPrioritaria() throws Exception {

        TarefaPrioritaria tarefa = new TarefaPrioritaria(
                "Entregar TaskManager",
                "Projeto intermediario",
                "Alta"
        );

        repository.salvar(tarefa);

        List<Tarefa> tarefas = repository.listarTodos();

        assertEquals(1, tarefas.size());

        TarefaPrioritaria recuperada = assertInstanceOf(
                TarefaPrioritaria.class,
                tarefas.get(0)
        );

        assertEquals("Entregar TaskManager", recuperada.getTitulo());
        assertEquals("Alta", recuperada.getPrioridade());
    }

    @Test
    void devePreservarEstadoDeTarefaConcluida() throws Exception {

        Tarefa tarefa = new Tarefa("Estudar JDBC", "Persistencia");

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        List<Tarefa> tarefas = repository.listarTodos();

        assertEquals(1, tarefas.size());
        assertTrue(tarefas.get(0).isConcluida());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremTarefas()
            throws Exception {

        assertTrue(repository.listarTodos().isEmpty());
    }

    @Test
    void deveRecuperarTarefasNaOrdemDeInsercao()
            throws Exception {

        repository.salvar(new Tarefa("Primeira tarefa", null));
        repository.salvar(new Tarefa("Segunda tarefa", null));
        repository.salvar(new Tarefa("Terceira tarefa", null));

        List<Tarefa> tarefas = repository.listarTodos();

        assertEquals(3, tarefas.size());

        assertEquals("Primeira tarefa", tarefas.get(0).getTitulo());
        assertEquals("Segunda tarefa", tarefas.get(1).getTitulo());
        assertEquals("Terceira tarefa", tarefas.get(2).getTitulo());

        assertNull(tarefas.get(0).getDescricao());
    }

    @Test
    void deveAtribuirIdentificadorAoSalvarTarefa()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Estudar Java",
                "Identidade persistente"
        );

        assertNull(tarefa.getId());

        repository.salvar(tarefa);

        assertNotNull(tarefa.getId());
        assertTrue(tarefa.getId() > 0);
    }

    @Test
    void devePreservarIdentificadorAoRecuperarTarefa()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Estudar SQLite",
                "Persistencia JDBC"
        );

        repository.salvar(tarefa);

        Tarefa recuperada = repository.listarTodos().get(0);

        assertNotNull(recuperada.getId());

        assertEquals(
                tarefa.getId(),
                recuperada.getId()
        );
    }

    @Test
    void deveAtualizarTituloEDescricaoDaTarefa()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Titulo original",
                "Descricao original"
        );

        repository.salvar(tarefa);

        tarefa.setTitulo("Titulo atualizado");
        tarefa.setDescricao("Descricao atualizada");

        assertTrue(repository.atualizar(tarefa));

        Tarefa recuperada = repository.listarTodos().get(0);

        assertEquals(tarefa.getId(), recuperada.getId());
        assertEquals("Titulo atualizado", recuperada.getTitulo());
        assertEquals("Descricao atualizada", recuperada.getDescricao());
        assertEquals(1, repository.listarTodos().size());
    }

    @Test
    void deveAtualizarEstadoDeConclusao()
            throws Exception {

        Tarefa tarefa = new Tarefa("Estudar Java", null);

        repository.salvar(tarefa);

        tarefa.setConcluida(true);

        assertTrue(repository.atualizar(tarefa));

        Tarefa recuperada = repository.listarTodos().get(0);

        assertTrue(recuperada.isConcluida());
    }

    @Test
    void deveAtualizarPrioridadeDaTarefa()
            throws Exception {

        TarefaPrioritaria tarefa = new TarefaPrioritaria(
                "Entregar projeto",
                null,
                "Baixa"
        );

        repository.salvar(tarefa);

        tarefa.setPrioridade("Alta");

        assertTrue(repository.atualizar(tarefa));

        TarefaPrioritaria recuperada = assertInstanceOf(
                TarefaPrioritaria.class,
                repository.listarTodos().get(0)
        );

        assertEquals("Alta", recuperada.getPrioridade());
    }

    @Test
    void deveRetornarFalseAoAtualizarTarefaInexistente()
            throws Exception {

        Tarefa tarefa = new Tarefa("Tarefa inexistente", null);

        tarefa.setId(999L);

        assertFalse(repository.atualizar(tarefa));
        assertTrue(repository.listarTodos().isEmpty());
    }

    @Test
    void deveRejeitarAtualizacaoDeTarefaSemId()
            throws Exception {

        Tarefa tarefa = new Tarefa("Tarefa nao persistida", null);

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.atualizar(tarefa)
        );
    }

    @Test
    void deveExcluirSomenteATarefaSelecionada()
            throws Exception {

        Tarefa primeira = new Tarefa("Primeira tarefa", null);
        Tarefa segunda = new Tarefa("Segunda tarefa", null);

        repository.salvar(primeira);
        repository.salvar(segunda);

        assertTrue(repository.excluir(primeira.getId()));

        List<Tarefa> tarefas = repository.listarTodos();

        assertEquals(1, tarefas.size());
        assertEquals(segunda.getId(), tarefas.get(0).getId());
        assertEquals("Segunda tarefa", tarefas.get(0).getTitulo());
    }

    @Test
    void deveRetornarFalseAoExcluirTarefaInexistente()
            throws Exception {

        Tarefa tarefa = new Tarefa("Tarefa existente", null);

        repository.salvar(tarefa);

        assertFalse(repository.excluir(999L));

        List<Tarefa> tarefas = repository.listarTodos();

        assertEquals(1, tarefas.size());
        assertEquals(tarefa.getId(), tarefas.get(0).getId());
    }

    @Test
    void deveRejeitarAtualizacaoDeTarefaNula() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.atualizar(null)
        );
    }

    @Test
    void deveRejeitarConexaoNulaNoConstrutor() {

        assertThrows(
                NullPointerException.class,
                () -> new SqliteTarefaRepository(null)
        );
    }

    @Test
    void deveRejeitarSalvamentoDeTarefaNula() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.salvar(null)
        );
    }
}

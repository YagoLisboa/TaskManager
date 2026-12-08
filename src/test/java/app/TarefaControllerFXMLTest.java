package app;

import controller.TarefaController;
import database.DatabaseInitializer;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import model.Tarefa;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.SqliteTarefaRepository;

import static org.junit.jupiter.api.Assertions.*;

class TarefaControllerFXMLTest {

    private static final int TIMEOUT_SEGUNDOS = 10;

    private Connection connection;
    private SqliteTarefaRepository repository;

    @BeforeAll
    static void iniciarJavaFx() throws InterruptedException {

        CountDownLatch inicializacao = new CountDownLatch(1);

        try {
            Platform.startup(inicializacao::countDown);
        } catch (IllegalStateException jaIniciado) {
            inicializacao.countDown();
        }

        assertTrue(
                inicializacao.await(
                        TIMEOUT_SEGUNDOS,
                        TimeUnit.SECONDS
                ),
                "O JavaFX não inicializou."
        );

        Platform.setImplicitExit(false);
    }

    @AfterAll
    static void encerrarJavaFx() {
        Platform.exit();
    }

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

        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void deveCarregarFXMLInjetarRepositorioEConcluirTarefa()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Estudar JavaFX",
                "Teste de integração da interface."
        );

        repository.salvar(tarefa);

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            assertInstanceOf(
                    TarefaController.class,
                    loader.getController()
            );

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Label contador = componente(
                    loader,
                    "lblTotalTarefas",
                    Label.class
            );

            Button concluir = componente(
                    loader,
                    "btnConcluir",
                    Button.class
            );

            Button editar = componente(
                    loader,
                    "btnEditar",
                    Button.class
            );

            Button excluir = componente(
                    loader,
                    "btnExcluir",
                    Button.class
            );

            // Verifica a estrutura da interface.

            assertEquals(5, tabela.getColumns().size());

            // Verifica a integração com o SQLite.

            assertEquals(1, tabela.getItems().size());

            Tarefa carregada = (Tarefa) tabela.getItems().get(0);

            assertEquals("Estudar JavaFX", carregada.getTitulo());

            assertEquals("1 tarefa", contador.getText());

            // Verifica o estado inicial dos botões.

            assertTrue(concluir.isDisabled());
            assertTrue(editar.isDisabled());
            assertTrue(excluir.isDisabled());

            // Seleciona uma tarefa.

            tabela.getSelectionModel().select(0);

            assertFalse(concluir.isDisabled());
            assertFalse(editar.isDisabled());
            assertFalse(excluir.isDisabled());

            // Executa a ação real do botão.

            concluir.fire();

            // Verifica a atualização na interface.

            Tarefa atualizada = (Tarefa) tabela.getItems().get(0);

            assertTrue(atualizada.isConcluida());

            assertTrue(concluir.isDisabled());

            // Verifica a persistência no banco.

            assertTrue(
                    repository.listarTodos().get(0).isConcluida()
            );
        });
    }

    @Test
    void deveManterTarefaQuandoUsuarioCancelaExclusao()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Tarefa para teste",
                "Não deve ser excluída."
        );

        repository.salvar(tarefa);

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface(
                    selecionada -> false
            );

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button excluir = componente(
                    loader,
                    "btnExcluir",
                    Button.class
            );

            Label contador = componente(
                    loader,
                    "lblTotalTarefas",
                    Label.class
            );

            tabela.getSelectionModel().select(0);

            assertFalse(excluir.isDisabled());

            excluir.fire();

            assertEquals(1, tabela.getItems().size());

            assertEquals("1 tarefa", contador.getText());

            assertEquals(1, repository.listarTodos().size());

            assertEquals(
                    tarefa.getId(),
                    repository.listarTodos().get(0).getId()
            );
        });
    }

    @Test
    void deveExcluirTarefaQuandoUsuarioConfirmaExclusao()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Tarefa para excluir",
                "Deve ser removida do SQLite."
        );

        repository.salvar(tarefa);

        AtomicReference<Tarefa> tarefaConfirmada =
                new AtomicReference<>();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface(
                    selecionada -> {
                        tarefaConfirmada.set(selecionada);
                        return true;
                    }
            );

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button excluir = componente(
                    loader,
                    "btnExcluir",
                    Button.class
            );

            Label contador = componente(
                    loader,
                    "lblTotalTarefas",
                    Label.class
            );

            tabela.getSelectionModel().select(0);

            assertFalse(excluir.isDisabled());

            excluir.fire();

            assertTrue(tabela.getItems().isEmpty());

            assertEquals("0 tarefas", contador.getText());

            assertTrue(repository.listarTodos().isEmpty());

            assertNotNull(tarefaConfirmada.get());

            assertEquals(
                    tarefa.getId(),
                    tarefaConfirmada.get().getId()
            );
        });
    }

    private FXMLLoader carregarInterface() throws Exception {

        return carregarInterface(
                new TarefaController(repository)
        );
    }

    private FXMLLoader carregarInterface(
            Predicate<Tarefa> confirmacao) throws Exception {

        return carregarInterface(
                new TarefaController(repository, confirmacao)
        );
    }

    private FXMLLoader carregarInterface(
            TarefaController controller) throws Exception {

        URL recursoFXML = getClass().getResource(
                "/fxml/main-view.fxml"
        );

        assertNotNull(recursoFXML);

        FXMLLoader loader = new FXMLLoader(recursoFXML);

        loader.setControllerFactory(tipo -> {

            if (tipo == TarefaController.class) {
                return controller;
            }

            throw new IllegalArgumentException(
                    "Controller não reconhecido: "
                    + tipo.getName()
            );
        });

        Parent raiz = loader.load();

        assertInstanceOf(BorderPane.class, raiz);

        URL recursoCSS = getClass().getResource(
                "/css/styles.css"
        );

        assertNotNull(recursoCSS);

        Scene cena = new Scene(raiz);

        cena.getStylesheets().add(
                recursoCSS.toExternalForm()
        );

        assertEquals(1, cena.getStylesheets().size());

        return loader;
    }

    private static <T> T componente(
            FXMLLoader loader,
            String id,
            Class<T> tipo) {

        Object componente = loader.getNamespace().get(id);

        assertNotNull(
                componente,
                "Componente não encontrado no FXML: " + id
        );

        return tipo.cast(componente);
    }

    private static void executarNaThreadJavaFx(
            ThrowingRunnable acao) throws Exception {

        FutureTask<Void> tarefa = new FutureTask<>(() -> {
            acao.executar();
            return null;
        });

        Platform.runLater(tarefa);

        try {
            tarefa.get(
                    TIMEOUT_SEGUNDOS,
                    TimeUnit.SECONDS
            );

        } catch (ExecutionException erro) {

            Throwable causa = erro.getCause();

            if (causa instanceof Exception excecao) {
                throw excecao;
            }

            if (causa instanceof Error erroFatal) {
                throw erroFatal;
            }

            throw new RuntimeException(causa);
        }
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void executar() throws Exception;
    }
}

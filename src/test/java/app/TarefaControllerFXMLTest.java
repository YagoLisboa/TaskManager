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
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import model.Tarefa;
import model.TarefaPrioritaria;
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
    void deveManterInterfaceOperacionalQuandoFalhaAoCarregarTarefasNaInicializacao()
            throws Exception {

        // Simula uma falha de conexão com o SQLite.
        connection.close();

        assertTrue(connection.isClosed());

        executarNaThreadJavaFx(() -> {

            // Fecha automaticamente o alerta de erro.
            AtomicReference<DialogPane> alertaCapturado =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                Window.getWindows()
                        .stream()
                        .filter(Window::isShowing)
                        .filter(janela -> janela.getScene() != null)
                        .filter(janela ->
                                janela.getScene().getRoot() instanceof DialogPane
                        )
                        .findFirst()
                        .ifPresent(janela ->
                                alertaCapturado.set(
                                        (DialogPane) janela.getScene().getRoot()
                                )
                        );

                fecharDialogoAberto();
            });

            // A inicialização tentará carregar as tarefas.
            FXMLLoader loader = carregarInterface();

            assertNotNull(
                    alertaCapturado.get(),
                    "A falha no carregamento deve apresentar um alerta."
            );

            assertEquals(
                    "Não foi possível carregar as tarefas.",
                    alertaCapturado.get().getHeaderText()
            );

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

            Button novaTarefa = componente(
                    loader,
                    "btnNovaTarefa",
                    Button.class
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

            // Verifica se a interface foi inicializada.
            assertNotNull(tabela);
            assertNotNull(contador);

            // Verifica se o estado inicial foi preservado.
            assertTrue(tabela.getItems().isEmpty());

            assertEquals(
                    "0 tarefas",
                    contador.getText()
            );

            // Ações gerais continuam disponíveis.
            assertFalse(novaTarefa.isDisabled());

            // Ações dependentes de seleção permanecem desabilitadas.
            assertTrue(concluir.isDisabled());
            assertTrue(editar.isDisabled());
            assertTrue(excluir.isDisabled());
        });
    }

    @Test
    void deveConcluirTarefaPrioritariaPelaInterfacePreservandoPrioridade()
            throws Exception {

        TarefaPrioritaria tarefa = new TarefaPrioritaria(
                "Estudar arquitetura",
                "Revisar os padrões de projeto.",
                "Alta"
        );

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button concluir = componente(
                    loader,
                    "btnConcluir",
                    Button.class
            );

            tabela.getSelectionModel().select(0);

            assertFalse(concluir.isDisabled());

            concluir.fire();

            // Verifica a atualização na interface.

            assertEquals(1, tabela.getItems().size());

            Tarefa exibida = (Tarefa) tabela.getItems().get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    exibida
            );

            TarefaPrioritaria prioritaria =
                    (TarefaPrioritaria) exibida;

            assertTrue(prioritaria.isConcluida());

            assertEquals("Alta", prioritaria.getPrioridade());

            assertEquals(
                    "Estudar arquitetura",
                    prioritaria.getTitulo()
            );

            assertEquals(
                    "Revisar os padrões de projeto.",
                    prioritaria.getDescricao()
            );

            assertEquals(idOriginal, prioritaria.getId());

            assertTrue(concluir.isDisabled());

            // Verifica a persistência no SQLite.

            var tarefasPersistidas = repository.listarTodos();

            assertEquals(1, tarefasPersistidas.size());

            Tarefa persistida = tarefasPersistidas.get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    persistida
            );

            TarefaPrioritaria prioridadePersistida =
                    (TarefaPrioritaria) persistida;

            assertTrue(prioridadePersistida.isConcluida());

            assertEquals("Alta", prioridadePersistida.getPrioridade());

            assertEquals(
                    "Estudar arquitetura",
                    prioridadePersistida.getTitulo()
            );

            assertEquals(
                    "Revisar os padrões de projeto.",
                    prioridadePersistida.getDescricao()
            );

            assertEquals(idOriginal, prioridadePersistida.getId());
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

    @Test
    void deveExcluirTarefaPrioritariaQuandoUsuarioConfirmaExclusao()
            throws Exception {

        TarefaPrioritaria tarefa = new TarefaPrioritaria(
                "Tarefa prioritária",
                "Deve ser removida do SQLite.",
                "Alta"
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

            // Verifica a remoção da interface.

            assertTrue(tabela.getItems().isEmpty());

            assertEquals("0 tarefas", contador.getText());

            // Verifica a remoção do SQLite.

            assertTrue(repository.listarTodos().isEmpty());

            // Verifica a tarefa recebida na confirmação.

            assertNotNull(tarefaConfirmada.get());

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    tarefaConfirmada.get()
            );

            assertEquals(
                    tarefa.getId(),
                    tarefaConfirmada.get().getId()
            );

            TarefaPrioritaria confirmada =
                    (TarefaPrioritaria) tarefaConfirmada.get();

            assertEquals("Alta", confirmada.getPrioridade());
        });
    }

    @Test
    void devePreservarTarefaQuandoFalhaAoExcluirNoBanco()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Tarefa original",
                "Deve permanecer no banco após falha na exclusão."
        );

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        // Simula uma falha real durante a exclusão no SQLite.
        try (java.sql.Statement statement = connection.createStatement()) {

            statement.execute("""
                CREATE TRIGGER impedir_exclusao
                BEFORE DELETE ON tarefas
                FOR EACH ROW
                BEGIN
                    SELECT RAISE(
                        ABORT,
                        'Falha simulada ao excluir tarefa'
                    );
                END;
                """);
        }

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface(
                    selecionada -> true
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

            // Fecha automaticamente o alerta de erro.
            Platform.runLater(() -> fecharDialogoAberto());

            excluir.fire();

            // Verifica se a tarefa continua na interface.
            assertEquals(1, tabela.getItems().size());

            Tarefa exibida = (Tarefa) tabela.getItems().get(0);

            assertEquals(idOriginal, exibida.getId());
            assertEquals("Tarefa original", exibida.getTitulo());

            assertEquals(
                    "Deve permanecer no banco após falha na exclusão.",
                    exibida.getDescricao()
            );

            assertTrue(exibida.isConcluida());

            // Verifica se o contador permanece correto.
            assertEquals("1 tarefa", contador.getText());

            // Verifica se a seleção foi preservada.
            Tarefa selecionada = (Tarefa)
                    tabela.getSelectionModel().getSelectedItem();

            assertNotNull(selecionada);
            assertEquals(idOriginal, selecionada.getId());

            // Verifica se o usuário pode tentar excluir novamente.
            assertFalse(
                    excluir.isDisabled(),
                    "O usuário deve poder tentar excluir novamente."
            );

            // Verifica se o registro continua no SQLite.
            var tarefasPersistidas = repository.listarTodos();

            assertEquals(1, tarefasPersistidas.size());

            Tarefa persistida = tarefasPersistidas.get(0);

            assertEquals(idOriginal, persistida.getId());
            assertEquals("Tarefa original", persistida.getTitulo());

            assertEquals(
                    "Deve permanecer no banco após falha na exclusão.",
                    persistida.getDescricao()
            );

            assertTrue(persistida.isConcluida());
        });
    }

    @Test
    void deveCadastrarNovaTarefaPelaInterface() throws Exception {

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            Button novaTarefa = componente(
                    loader,
                    "btnNovaTarefa",
                    Button.class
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

            assertTrue(tabela.getItems().isEmpty());

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {
                    preencherDialogoTarefa(
                            "Estudar JavaFX",
                            "Testar cadastro pela interface."
                    );

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            novaTarefa.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao interagir com o formulário.",
                        erroInteracao.get()
                );
            }

            assertEquals(1, tabela.getItems().size());

            Tarefa cadastrada =
                    (Tarefa) tabela.getItems().get(0);

            assertEquals("Estudar JavaFX", cadastrada.getTitulo());

            assertEquals(
                    "Testar cadastro pela interface.",
                    cadastrada.getDescricao()
            );

            assertNotNull(cadastrada.getId());

            assertFalse(cadastrada.isConcluida());

            assertEquals("1 tarefa", contador.getText());

            Tarefa persistida = repository.listarTodos().get(0);

            assertEquals(
                    cadastrada.getId(),
                    persistida.getId()
            );

            assertEquals(
                    "Estudar JavaFX",
                    persistida.getTitulo()
            );

            assertEquals(
                    "Testar cadastro pela interface.",
                    persistida.getDescricao()
            );

            assertFalse(persistida.isConcluida());
        });
    }

    @Test
    void devePreservarInterfaceQuandoFalhaAoCadastrarNoBanco()
            throws Exception {

        // Simula uma falha real durante a inserção no SQLite.
        try (java.sql.Statement statement = connection.createStatement()) {

            statement.execute("""
                CREATE TRIGGER impedir_cadastro
                BEFORE INSERT ON tarefas
                FOR EACH ROW
                BEGIN
                    SELECT RAISE(
                        ABORT,
                        'Falha simulada ao cadastrar tarefa'
                    );
                END;
                """);
        }

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            Button novaTarefa = componente(
                    loader,
                    "btnNovaTarefa",
                    Button.class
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

            assertTrue(tabela.getItems().isEmpty());

            assertEquals("0 tarefas", contador.getText());

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {

                    preencherDialogoTarefa(
                            "Nova tarefa",
                            "Descrição da tarefa que não será cadastrada."
                    );

                    // Fecha o alerta de erro após a falha no SQLite.
                    Platform.runLater(() -> fecharDialogoAberto());

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            novaTarefa.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao interagir com o formulário de cadastro.",
                        erroInteracao.get()
                );
            }

            // Verifica que a interface permaneceu inalterada.
            assertTrue(
                    tabela.getItems().isEmpty(),
                    "A tarefa não deve aparecer na tabela."
            );

            assertEquals(
                    "0 tarefas",
                    contador.getText(),
                    "O contador não deve ser alterado."
            );

            // Verifica que nenhum registro foi inserido no SQLite.
            assertTrue(
                    repository.listarTodos().isEmpty(),
                    "O banco não deve conter a tarefa rejeitada."
            );
        });
    }

    @Test
    void deveCadastrarTarefaPrioritariaPelaInterfaceEPersistirPrioridade()
            throws Exception {

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            Button novaTarefa = componente(
                    loader,
                    "btnNovaTarefa",
                    Button.class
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

            assertTrue(tabela.getItems().isEmpty());

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {

                    preencherDialogoTarefa(
                            "Revisar arquitetura",
                            "Estudar os padrões de projeto.",
                            "Alta"
                    );

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            novaTarefa.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao cadastrar tarefa prioritária.",
                        erroInteracao.get()
                );
            }

            assertEquals(1, tabela.getItems().size());

            Tarefa cadastrada =
                    (Tarefa) tabela.getItems().get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    cadastrada
            );

            TarefaPrioritaria prioritaria =
                    (TarefaPrioritaria) cadastrada;

            assertEquals(
                    "Revisar arquitetura",
                    prioritaria.getTitulo()
            );

            assertEquals(
                    "Estudar os padrões de projeto.",
                    prioritaria.getDescricao()
            );

            assertEquals("Alta", prioritaria.getPrioridade());

            assertNotNull(prioritaria.getId());

            assertFalse(prioritaria.isConcluida());

            assertEquals("1 tarefa", contador.getText());

            // Verifica a persistência no SQLite.

            var tarefasPersistidas = repository.listarTodos();

            assertEquals(1, tarefasPersistidas.size());

            Tarefa persistida = tarefasPersistidas.get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    persistida
            );

            TarefaPrioritaria prioritariaPersistida =
                    (TarefaPrioritaria) persistida;

            assertEquals(
                    prioritaria.getId(),
                    prioritariaPersistida.getId()
            );

            assertEquals(
                    "Alta",
                    prioritariaPersistida.getPrioridade()
            );

            assertEquals(
                    "Revisar arquitetura",
                    prioritariaPersistida.getTitulo()
            );
        });
    }

    @Test
    void deveImpedirCadastroQuandoTituloContemApenasEspacos()
            throws Exception {

        AtomicReference<Throwable> erroInteracao =
                new AtomicReference<>();

        AtomicReference<Boolean> alertaExibido =
                new AtomicReference<>(false);

        AtomicReference<Boolean> formularioPermaneceuAberto =
                new AtomicReference<>(false);

        AtomicReference<String> tituloPreservado =
                new AtomicReference<>();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            Button novaTarefa = componente(
                    loader,
                    "btnNovaTarefa",
                    Button.class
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

            assertTrue(tabela.getItems().isEmpty());

            Platform.runLater(() -> {

                try {

                    DialogPane formulario =
                            localizarDialogoAberto("Nova tarefa");

                    Window janelaFormulario =
                            formulario.getScene().getWindow();

                    TextField campoTitulo = (TextField)
                            formulario.lookup(".text-field");

                    TextArea campoDescricao = (TextArea)
                            formulario.lookup(".text-area");

                    assertNotNull(campoTitulo);
                    assertNotNull(campoDescricao);

                    campoTitulo.setText("   ");

                    campoDescricao.setText("Descrição de teste.");

                    ButtonType botaoSalvar =
                            formulario.getButtonTypes()
                                    .stream()
                                    .filter(tipo ->
                                            tipo.getButtonData()
                                            == ButtonBar.ButtonData.OK_DONE
                                    )
                                    .findFirst()
                                    .orElseThrow();

                    Button salvar = (Button)
                            formulario.lookupButton(botaoSalvar);

                    assertNotNull(salvar);

                    // Aguarda o alerta de validação aparecer.
                    Platform.runLater(() -> {

                        if (!janelaFormulario.isShowing()) {
                            return;
                        }

                        try {

                            DialogPane alerta =
                                    localizarDialogoAberto("Atenção");

                            assertEquals(
                                    "O título da tarefa é obrigatório.",
                                    alerta.getContentText()
                            );

                            Button confirmar = (Button)
                                    alerta.lookupButton(ButtonType.OK);

                            assertNotNull(confirmar);

                            alertaExibido.set(true);

                            confirmar.fire();

                        } catch (Throwable erro) {

                            erroInteracao.set(erro);

                            fecharDialogosAbertos();
                        }
                    });

                    // Tenta salvar com título inválido.
                    salvar.fire();

                    formularioPermaneceuAberto.set(
                            janelaFormulario.isShowing()
                    );

                    tituloPreservado.set(campoTitulo.getText());

                    // Fecha o formulário para finalizar o teste.
                    Button cancelar = (Button)
                            formulario.lookupButton(ButtonType.CANCEL);

                    assertNotNull(cancelar);

                    cancelar.fire();

                } catch (Throwable erro) {

                    erroInteracao.set(erro);

                    fecharDialogosAbertos();
                }
            });

            novaTarefa.fire();

            if (erroInteracao.get() != null) {

                throw new AssertionError(
                        "Falha ao testar cadastro com título inválido.",
                        erroInteracao.get()
                );
            }

            // Verifica o comportamento esperado.

            assertTrue(
                    alertaExibido.get(),
                    "O sistema deveria apresentar um aviso."
            );

            assertTrue(
                    formularioPermaneceuAberto.get(),
                    "O formulário deveria permanecer aberto."
            );

            assertEquals(
                    "   ",
                    tituloPreservado.get(),
                    "O conteúdo digitado deveria ser preservado."
            );

            assertTrue(
                    tabela.getItems().isEmpty(),
                    "Nenhuma tarefa deveria aparecer na tabela."
            );

            assertEquals("0 tarefas", contador.getText());

            assertTrue(
                    repository.listarTodos().isEmpty(),
                    "Nenhuma tarefa deveria ser gravada no SQLite."
            );
        });
    }

    @Test
    void deveImpedirEdicaoQuandoTituloContemApenasEspacos()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Titulo original",
                "Descricao original"
        );

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        AtomicReference<Throwable> erroInteracao =
                new AtomicReference<>();

        AtomicReference<Boolean> alertaExibido =
                new AtomicReference<>(false);

        AtomicReference<Boolean> formularioPermaneceuAberto =
                new AtomicReference<>(false);

        AtomicReference<String> tituloPreservado =
                new AtomicReference<>();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button editar = componente(
                    loader,
                    "btnEditar",
                    Button.class
            );

            Label contador = componente(
                    loader,
                    "lblTotalTarefas",
                    Label.class
            );

            tabela.getSelectionModel().select(0);

            assertFalse(editar.isDisabled());

            Platform.runLater(() -> {

                try {

                    DialogPane formulario =
                            localizarDialogoAberto("Editar tarefa");

                    Window janelaFormulario =
                            formulario.getScene().getWindow();

                    TextField campoTitulo = (TextField)
                            formulario.lookup(".text-field");

                    assertNotNull(campoTitulo);

                    campoTitulo.setText("   ");

                    ButtonType botaoSalvar =
                            formulario.getButtonTypes()
                                    .stream()
                                    .filter(tipo ->
                                            tipo.getButtonData()
                                            == ButtonBar.ButtonData.OK_DONE
                                    )
                                    .findFirst()
                                    .orElseThrow();

                    Button salvar = (Button)
                            formulario.lookupButton(botaoSalvar);

                    assertNotNull(salvar);

                    Platform.runLater(() -> {

                        if (!janelaFormulario.isShowing()) {
                            return;
                        }

                        try {

                            DialogPane alerta =
                                    localizarDialogoAberto("Atenção");

                            assertEquals(
                                    "O título da tarefa é obrigatório.",
                                    alerta.getContentText()
                            );

                            Button confirmar = (Button)
                                    alerta.lookupButton(ButtonType.OK);

                            assertNotNull(confirmar);

                            alertaExibido.set(true);

                            confirmar.fire();

                        } catch (Throwable erro) {

                            erroInteracao.set(erro);

                            fecharDialogosAbertos();
                        }
                    });

                    salvar.fire();

                    formularioPermaneceuAberto.set(
                            janelaFormulario.isShowing()
                    );

                    tituloPreservado.set(campoTitulo.getText());

                    Button cancelar = (Button)
                            formulario.lookupButton(ButtonType.CANCEL);

                    assertNotNull(cancelar);

                    cancelar.fire();

                } catch (Throwable erro) {

                    erroInteracao.set(erro);

                    fecharDialogosAbertos();
                }
            });

            editar.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao testar edição com título inválido.",
                        erroInteracao.get()
                );
            }

            assertTrue(
                    alertaExibido.get(),
                    "O sistema deveria apresentar um aviso."
            );

            assertTrue(
                    formularioPermaneceuAberto.get(),
                    "O formulário deveria permanecer aberto."
            );

            assertEquals("   ", tituloPreservado.get());

            assertEquals(1, tabela.getItems().size());

            Tarefa exibida = (Tarefa) tabela.getItems().get(0);

            assertEquals(idOriginal, exibida.getId());
            assertEquals("Titulo original", exibida.getTitulo());
            assertEquals("Descricao original", exibida.getDescricao());
            assertTrue(exibida.isConcluida());

            assertEquals("1 tarefa", contador.getText());

            var tarefasPersistidas = repository.listarTodos();

            assertEquals(
                    1,
                    tarefasPersistidas.size(),
                    "A edição inválida não deve alterar a quantidade de registros."
            );

            Tarefa persistida = tarefasPersistidas.get(0);

            assertEquals(idOriginal, persistida.getId());
            assertEquals("Titulo original", persistida.getTitulo());
            assertEquals("Descricao original", persistida.getDescricao());
            assertTrue(persistida.isConcluida());
        });
    }

    @Test
    void deveEditarTarefaPelaInterfacePreservandoIdentidadeEConclusao()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Titulo original",
                "Descricao original"
        );

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button editar = componente(
                    loader,
                    "btnEditar",
                    Button.class
            );

            Label contador = componente(
                    loader,
                    "lblTotalTarefas",
                    Label.class
            );

            tabela.getSelectionModel().select(0);

            assertFalse(editar.isDisabled());

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {

                    preencherDialogoTarefa(
                            "Titulo atualizado",
                            "Descricao atualizada"
                    );

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            editar.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao interagir com o formulário de edição.",
                        erroInteracao.get()
                );
            }

            assertEquals(1, tabela.getItems().size());

            Tarefa editada = (Tarefa) tabela.getItems().get(0);

            assertEquals("Titulo atualizado", editada.getTitulo());

            assertEquals(
                    "Descricao atualizada",
                    editada.getDescricao()
            );

            assertEquals(idOriginal, editada.getId());

            assertTrue(editada.isConcluida());

            assertEquals("1 tarefa", contador.getText());

            Tarefa persistida = repository.listarTodos().get(0);

            assertEquals(idOriginal, persistida.getId());

            assertEquals(
                    "Titulo atualizado",
                    persistida.getTitulo()
            );

            assertEquals(
                    "Descricao atualizada",
                    persistida.getDescricao()
            );

            assertTrue(persistida.isConcluida());
        });
    }

    @Test
    void deveConverterTarefaComumEmPrioritariaPelaInterface()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Tarefa comum",
                "Descrição original"
        );

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button editar = componente(
                    loader,
                    "btnEditar",
                    Button.class
            );

            Label contador = componente(
                    loader,
                    "lblTotalTarefas",
                    Label.class
            );

            tabela.getSelectionModel().select(0);

            Tarefa originalNaTabela =
                    (Tarefa) tabela.getItems().get(0);

            assertFalse(
                    originalNaTabela instanceof TarefaPrioritaria,
                    "A tarefa inicial deveria ser comum."
            );

            assertEquals(idOriginal, originalNaTabela.getId());

            assertFalse(editar.isDisabled());

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {

                    preencherDialogoTarefa(
                            "Revisar arquitetura",
                            "Estudar os padrões de projeto.",
                            "Alta"
                    );

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            editar.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao converter tarefa comum em prioritária.",
                        erroInteracao.get()
                );
            }

            assertEquals(1, tabela.getItems().size());

            Tarefa editada = (Tarefa) tabela.getItems().get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    editada
            );

            TarefaPrioritaria prioritaria =
                    (TarefaPrioritaria) editada;

            assertEquals(
                    "Revisar arquitetura",
                    prioritaria.getTitulo()
            );

            assertEquals(
                    "Estudar os padrões de projeto.",
                    prioritaria.getDescricao()
            );

            assertEquals("Alta", prioritaria.getPrioridade());

            assertEquals(idOriginal, prioritaria.getId());

            assertTrue(prioritaria.isConcluida());

            assertEquals("1 tarefa", contador.getText());

            // Verifica a persistência no SQLite.

            var tarefasPersistidas = repository.listarTodos();

            assertEquals(1, tarefasPersistidas.size());

            Tarefa persistida = tarefasPersistidas.get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    persistida
            );

            TarefaPrioritaria prioridadePersistida =
                    (TarefaPrioritaria) persistida;

            assertEquals(idOriginal, prioridadePersistida.getId());

            assertEquals(
                    "Revisar arquitetura",
                    prioridadePersistida.getTitulo()
            );

            assertEquals(
                    "Estudar os padrões de projeto.",
                    prioridadePersistida.getDescricao()
            );

            assertEquals(
                    "Alta",
                    prioridadePersistida.getPrioridade()
            );

            assertTrue(prioridadePersistida.isConcluida());
        });
    }

    @Test
    void deveConverterTarefaPrioritariaEmComumPelaInterface()
            throws Exception {

        TarefaPrioritaria tarefa = new TarefaPrioritaria(
                "Tarefa prioritária",
                "Descrição original",
                "Alta"
        );

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button editar = componente(
                    loader,
                    "btnEditar",
                    Button.class
            );

            Label contador = componente(
                    loader,
                    "lblTotalTarefas",
                    Label.class
            );

            tabela.getSelectionModel().select(0);

            Tarefa originalNaTabela =
                    (Tarefa) tabela.getItems().get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    originalNaTabela,
                    "A tarefa inicial deveria ser prioritária."
            );

            TarefaPrioritaria originalPrioritaria =
                    (TarefaPrioritaria) originalNaTabela;

            assertEquals("Alta", originalPrioritaria.getPrioridade());
            assertEquals(idOriginal, originalPrioritaria.getId());

            assertTrue(originalPrioritaria.isConcluida());

            assertFalse(editar.isDisabled());

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {

                    preencherDialogoTarefa(
                            "Revisar documentação",
                            "Descrição atualizada",
                            "Sem prioridade"
                    );

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            editar.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao converter tarefa prioritária em comum.",
                        erroInteracao.get()
                );
            }

            assertEquals(1, tabela.getItems().size());

            Tarefa editada = (Tarefa) tabela.getItems().get(0);

            assertFalse(
                    editada instanceof TarefaPrioritaria,
                    "A tarefa não deve continuar sendo prioritária."
            );

            assertEquals(
                    "Revisar documentação",
                    editada.getTitulo()
            );

            assertEquals(
                    "Descrição atualizada",
                    editada.getDescricao()
            );

            assertEquals(idOriginal, editada.getId());

            assertTrue(editada.isConcluida());

            assertEquals("1 tarefa", contador.getText());

            // Verifica a persistência no SQLite.

            var tarefasPersistidas = repository.listarTodos();

            assertEquals(1, tarefasPersistidas.size());

            Tarefa persistida = tarefasPersistidas.get(0);

            assertFalse(
                    persistida instanceof TarefaPrioritaria,
                    "A prioridade deve ser removida também do banco."
            );

            assertEquals(idOriginal, persistida.getId());

            assertEquals(
                    "Revisar documentação",
                    persistida.getTitulo()
            );

            assertEquals(
                    "Descrição atualizada",
                    persistida.getDescricao()
            );

            assertTrue(persistida.isConcluida());
        });
    }

    @Test
    void deveAlterarPrioridadeDeTarefaPrioritariaPelaInterface()
            throws Exception {

        TarefaPrioritaria tarefa = new TarefaPrioritaria(
                "Tarefa prioritária",
                "Descrição original",
                "Alta"
        );

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button editar = componente(
                    loader,
                    "btnEditar",
                    Button.class
            );

            Label contador = componente(
                    loader,
                    "lblTotalTarefas",
                    Label.class
            );

            tabela.getSelectionModel().select(0);

            assertFalse(editar.isDisabled());

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {

                    alterarPrioridadeNoDialogo(
                            "Tarefa prioritária",
                            "Descrição original",
                            "Alta",
                            "Média"
                    );

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            editar.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao alterar prioridade da tarefa.",
                        erroInteracao.get()
                );
            }

            assertEquals(1, tabela.getItems().size());

            Tarefa editada = (Tarefa) tabela.getItems().get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    editada
            );

            TarefaPrioritaria prioritaria =
                    (TarefaPrioritaria) editada;

            assertEquals("Média", prioritaria.getPrioridade());
            assertEquals(idOriginal, prioritaria.getId());
            assertEquals("Tarefa prioritária", prioritaria.getTitulo());
            assertEquals("Descrição original", prioritaria.getDescricao());
            assertTrue(prioritaria.isConcluida());

            assertEquals("1 tarefa", contador.getText());

            // Verifica a persistência no SQLite.

            var tarefasPersistidas = repository.listarTodos();

            assertEquals(1, tarefasPersistidas.size());

            Tarefa persistida = tarefasPersistidas.get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    persistida
            );

            TarefaPrioritaria prioridadePersistida =
                    (TarefaPrioritaria) persistida;

            assertEquals(idOriginal, prioridadePersistida.getId());
            assertEquals("Média", prioridadePersistida.getPrioridade());
            assertEquals("Tarefa prioritária", prioridadePersistida.getTitulo());
            assertEquals("Descrição original", prioridadePersistida.getDescricao());
            assertTrue(prioridadePersistida.isConcluida());
        });
    }

    @Test
    void deveCancelarAlteracaoDePrioridadeSemModificarTarefaNaInterfaceOuNoBanco()
            throws Exception {

        TarefaPrioritaria tarefa = new TarefaPrioritaria(
                "Tarefa prioritária",
                "Descrição original",
                "Alta"
        );

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button editar = componente(
                    loader,
                    "btnEditar",
                    Button.class
            );

            tabela.getSelectionModel().select(0);

            assertFalse(editar.isDisabled());

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {

                    alterarCamposEDescartarDialogo(
                            "Título modificado",
                            "Descrição modificada",
                            "Alta",
                            "Média"
                    );

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            editar.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao cancelar alteração de prioridade.",
                        erroInteracao.get()
                );
            }

            assertEquals(1, tabela.getItems().size());

            Tarefa exibida = (Tarefa) tabela.getItems().get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    exibida
            );

            TarefaPrioritaria prioritaria =
                    (TarefaPrioritaria) exibida;

            assertEquals("Tarefa prioritária", prioritaria.getTitulo());
            assertEquals("Descrição original", prioritaria.getDescricao());
            assertEquals("Alta", prioritaria.getPrioridade());

            assertEquals(idOriginal, prioritaria.getId());

            assertTrue(prioritaria.isConcluida());

            // Verifica se o banco permaneceu inalterado.

            var tarefasPersistidas = repository.listarTodos();

            assertEquals(1, tarefasPersistidas.size());

            Tarefa persistida = tarefasPersistidas.get(0);

            assertInstanceOf(
                    TarefaPrioritaria.class,
                    persistida
            );

            TarefaPrioritaria prioridadePersistida =
                    (TarefaPrioritaria) persistida;

            assertEquals("Tarefa prioritária", prioridadePersistida.getTitulo());
            assertEquals("Descrição original", prioridadePersistida.getDescricao());
            assertEquals("Alta", prioridadePersistida.getPrioridade());

            assertEquals(idOriginal, prioridadePersistida.getId());

            assertTrue(prioridadePersistida.isConcluida());
        });
    }

    @Test
    void deveCancelarEdicaoSemAlterarTarefaNaInterfaceOuNoBanco()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Titulo original",
                "Descricao original"
        );

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button editar = componente(
                    loader,
                    "btnEditar",
                    Button.class
            );

            tabela.getSelectionModel().select(0);

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {

                    alterarCamposEDescartarDialogo(
                            "Titulo modificado",
                            "Descricao modificada"
                    );

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            editar.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao cancelar a edição.",
                        erroInteracao.get()
                );
            }

            assertEquals(1, tabela.getItems().size());

            Tarefa exibida = (Tarefa) tabela.getItems().get(0);

            assertEquals("Titulo original", exibida.getTitulo());

            assertEquals(
                    "Descricao original",
                    exibida.getDescricao()
            );

            assertEquals(idOriginal, exibida.getId());

            assertTrue(exibida.isConcluida());

            Tarefa persistida = repository.listarTodos().get(0);

            assertEquals("Titulo original", persistida.getTitulo());

            assertEquals(
                    "Descricao original",
                    persistida.getDescricao()
            );

            assertEquals(idOriginal, persistida.getId());

            assertTrue(persistida.isConcluida());
        });
    }

    @Test
    void devePreservarEstadoDaTarefaQuandoFalhaAoConcluirNoBanco()
            throws Exception {

        Tarefa tarefa = new Tarefa(
                "Concluir atividade",
                "Tarefa utilizada para testar falha no banco."
        );

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        // Simula uma falha real durante a atualização do SQLite.
        try (java.sql.Statement statement = connection.createStatement()) {

            statement.execute("""
                CREATE TRIGGER impedir_conclusao
                BEFORE UPDATE OF concluida ON tarefas
                FOR EACH ROW
                WHEN NEW.concluida = 1
                BEGIN
                    SELECT RAISE(
                        ABORT,
                        'Falha simulada ao concluir tarefa'
                    );
                END;
                """);
        }

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button concluir = componente(
                    loader,
                    "btnConcluir",
                    Button.class
            );

            tabela.getSelectionModel().select(0);

            assertFalse(concluir.isDisabled());

            // Fecha automaticamente o alerta de erro.
            Platform.runLater(() -> fecharDialogoAberto());

            concluir.fire();

            assertEquals(1, tabela.getItems().size());

            Tarefa exibida = (Tarefa) tabela.getItems().get(0);

            Tarefa persistida = repository.listarTodos().get(0);

            assertEquals(idOriginal, exibida.getId());

            assertEquals(idOriginal, persistida.getId());

            assertFalse(
                    persistida.isConcluida(),
                    "O banco não deveria registrar a conclusão."
            );

            assertFalse(
                    exibida.isConcluida(),
                    "A interface deve preservar o estado original após a falha."
            );

            assertFalse(
                    concluir.isDisabled(),
                    "O usuário deve poder tentar concluir novamente."
            );
        });
    }

    @Test
    void devePreservarTarefaQuandoFalhaAoAtualizarNoBanco()
            throws Exception {

        TarefaPrioritaria tarefa = new TarefaPrioritaria(
                "Tarefa original",
                "Descrição original",
                "Alta"
        );

        tarefa.setConcluida(true);

        repository.salvar(tarefa);

        Long idOriginal = tarefa.getId();

        // Simula uma falha real durante a atualização do SQLite.
        try (java.sql.Statement statement = connection.createStatement()) {

            statement.execute("""
                CREATE TRIGGER impedir_atualizacao
                BEFORE UPDATE ON tarefas
                FOR EACH ROW
                BEGIN
                    SELECT RAISE(
                        ABORT,
                        'Falha simulada ao atualizar tarefa'
                    );
                END;
                """);
        }

        executarNaThreadJavaFx(() -> {

            FXMLLoader loader = carregarInterface();

            TableView<?> tabela = componente(
                    loader,
                    "tabelaTarefas",
                    TableView.class
            );

            Button editar = componente(
                    loader,
                    "btnEditar",
                    Button.class
            );

            tabela.getSelectionModel().select(0);

            assertFalse(editar.isDisabled());

            AtomicReference<Throwable> erroInteracao =
                    new AtomicReference<>();

            Platform.runLater(() -> {

                try {

                    preencherDialogoTarefa(
                            "Título modificado",
                            "Descrição modificada",
                            "Média"
                    );

                    // Fecha o alerta de erro após a falha no SQLite.
                    Platform.runLater(() -> fecharDialogoAberto());

                } catch (Throwable erro) {

                    erroInteracao.set(erro);
                    fecharDialogoAberto();
                }
            });

            editar.fire();

            if (erroInteracao.get() != null) {
                throw new AssertionError(
                        "Falha ao interagir com o formulário de edição.",
                        erroInteracao.get()
                );
            }

            // Verifica a interface.
            assertEquals(1, tabela.getItems().size());

            Tarefa exibida = (Tarefa) tabela.getItems().get(0);

            assertInstanceOf(TarefaPrioritaria.class, exibida);

            TarefaPrioritaria prioritaria =
                    (TarefaPrioritaria) exibida;

            assertEquals(idOriginal, prioritaria.getId());
            assertEquals("Tarefa original", prioritaria.getTitulo());
            assertEquals("Descrição original", prioritaria.getDescricao());
            assertEquals("Alta", prioritaria.getPrioridade());
            assertTrue(prioritaria.isConcluida());

            // Verifica a preservação da seleção.

            Tarefa selecionada = (Tarefa)
                    tabela.getSelectionModel().getSelectedItem();

            assertNotNull(selecionada);

            assertEquals(
                    idOriginal,
                    selecionada.getId()
            );

            assertFalse(
                    editar.isDisabled(),
                    "O usuário deve poder tentar editar novamente."
            );

            // Verifica se o SQLite permaneceu inalterado.
            var tarefasPersistidas = repository.listarTodos();

            assertEquals(1, tarefasPersistidas.size());

            Tarefa persistida = tarefasPersistidas.get(0);

            assertInstanceOf(TarefaPrioritaria.class, persistida);

            TarefaPrioritaria prioridadePersistida =
                    (TarefaPrioritaria) persistida;

            assertEquals(idOriginal, prioridadePersistida.getId());
            assertEquals("Tarefa original", prioridadePersistida.getTitulo());
            assertEquals("Descrição original", prioridadePersistida.getDescricao());
            assertEquals("Alta", prioridadePersistida.getPrioridade());
            assertTrue(prioridadePersistida.isConcluida());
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

    private static void preencherDialogoTarefa(
            String titulo,
            String descricao) {

        preencherDialogoTarefa(
                titulo,
                descricao,
                "Sem prioridade"
        );
    }

    private static void preencherDialogoTarefa(
            String titulo,
            String descricao,
            String prioridade) {

        DialogPane dialogo = localizarDialogoAberto();

        TextField campoTitulo = (TextField)
                dialogo.lookup(".text-field");

        TextArea campoDescricao = (TextArea)
                dialogo.lookup(".text-area");

        ComboBox<?> campoPrioridade = (ComboBox<?>)
                dialogo.lookup(".combo-box");

        assertNotNull(campoTitulo);
        assertNotNull(campoDescricao);
        assertNotNull(campoPrioridade);

        campoTitulo.setText(titulo);
        campoDescricao.setText(descricao);

        assertTrue(
                campoPrioridade.getItems().contains(prioridade),
                "A prioridade informada deve existir no formulário."
        );

        int indice = campoPrioridade.getItems()
                .indexOf(prioridade);

        campoPrioridade.getSelectionModel().select(indice);

        ButtonType botaoSalvar = dialogo.getButtonTypes()
                .stream()
                .filter(tipo ->
                        tipo.getButtonData()
                        == ButtonBar.ButtonData.OK_DONE
                )
                .findFirst()
                .orElseThrow();

        Button salvar = (Button)
                dialogo.lookupButton(botaoSalvar);

        salvar.fire();
    }

    private static void alterarCamposEDescartarDialogo(
            String titulo,
            String descricao) {

        alterarCamposEDescartarDialogo(
                titulo,
                descricao,
                null,
                null
        );
    }

    private static void alterarCamposEDescartarDialogo(
            String titulo,
            String descricao,
            String prioridadeAtual,
            String novaPrioridade) {

        DialogPane dialogo = localizarDialogoAberto();

        TextField campoTitulo = (TextField)
                dialogo.lookup(".text-field");

        TextArea campoDescricao = (TextArea)
                dialogo.lookup(".text-area");

        assertNotNull(campoTitulo);
        assertNotNull(campoDescricao);

        campoTitulo.setText(titulo);
        campoDescricao.setText(descricao);

        if (novaPrioridade != null) {

            ComboBox<?> campoPrioridade = (ComboBox<?>)
                    dialogo.lookup(".combo-box");

            assertNotNull(campoPrioridade);

            assertEquals(
                    prioridadeAtual,
                    campoPrioridade.getValue()
            );

            assertTrue(
                    campoPrioridade.getItems().contains(novaPrioridade)
            );

            campoPrioridade.getSelectionModel().select(
                    campoPrioridade.getItems().indexOf(novaPrioridade)
            );

            assertEquals(
                    novaPrioridade,
                    campoPrioridade.getValue(),
                    "A prioridade deve ser alterada antes de cancelar."
            );

        }

        Button cancelar = (Button)
                dialogo.lookupButton(ButtonType.CANCEL);

        assertNotNull(cancelar);

        cancelar.fire();
    }

    private static DialogPane localizarDialogoAberto(
            String titulo) {

        return Window.getWindows()
                .stream()
                .filter(Stage.class::isInstance)
                .map(Stage.class::cast)
                .filter(janela ->
                        titulo.equals(janela.getTitle())
                )
                .map(Stage::getScene)
                .filter(cena -> cena != null)
                .map(Scene::getRoot)
                .filter(DialogPane.class::isInstance)
                .map(DialogPane.class::cast)
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "Diálogo não encontrado: " + titulo
                        )
                );
    }

    private static void fecharDialogosAbertos() {

        Window.getWindows()
                .stream()
                .filter(Window::isShowing)
                .filter(janela -> janela.getScene() != null)
                .filter(janela ->
                        janela.getScene().getRoot()
                        instanceof DialogPane
                )
                .toList()
                .forEach(Window::hide);
    }

    private static DialogPane localizarDialogoAberto() {

        return Window.getWindows()
                .stream()
                .filter(Window::isShowing)
                .map(Window::getScene)
                .filter(cena -> cena != null)
                .map(Scene::getRoot)
                .filter(DialogPane.class::isInstance)
                .map(DialogPane.class::cast)
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "Nenhum diálogo foi encontrado."
                        )
                );
    }

    private static void fecharDialogoAberto() {

        Window.getWindows()
                .stream()
                .filter(Window::isShowing)
                .filter(janela -> janela.getScene() != null)
                .filter(janela ->
                        janela.getScene().getRoot()
                        instanceof DialogPane
                )
                .findFirst()
                .ifPresent(janela -> janela.hide());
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

    private static void alterarPrioridadeNoDialogo(
            String tituloEsperado,
            String descricaoEsperada,
            String prioridadeAtual,
            String novaPrioridade) {

        DialogPane dialogo = localizarDialogoAberto();

        TextField campoTitulo = (TextField)
                dialogo.lookup(".text-field");

        TextArea campoDescricao = (TextArea)
                dialogo.lookup(".text-area");

        ComboBox<?> campoPrioridade = (ComboBox<?>)
                dialogo.lookup(".combo-box");

        assertNotNull(campoTitulo);
        assertNotNull(campoDescricao);
        assertNotNull(campoPrioridade);

        assertEquals(tituloEsperado, campoTitulo.getText());
        assertEquals(descricaoEsperada, campoDescricao.getText());
        assertEquals(prioridadeAtual, campoPrioridade.getValue());

        assertTrue(
                campoPrioridade.getItems().contains(novaPrioridade),
                "A nova prioridade deve existir no formulário."
        );

        int indice = campoPrioridade.getItems()
                .indexOf(novaPrioridade);

        campoPrioridade.getSelectionModel().select(indice);

        ButtonType botaoSalvar = dialogo.getButtonTypes()
                .stream()
                .filter(tipo ->
                        tipo.getButtonData()
                        == ButtonBar.ButtonData.OK_DONE
                )
                .findFirst()
                .orElseThrow();

        Button salvar = (Button)
                dialogo.lookupButton(botaoSalvar);

        assertNotNull(salvar);

        salvar.fire();
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void executar() throws Exception;
    }
}

package controller;

import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import model.Tarefa;
import model.TarefaPrioritaria;
import repository.SqliteTarefaRepository;

public class TarefaController {

    private final SqliteTarefaRepository repository;
    private final Predicate<Tarefa> confirmacaoExclusao;

    private final ObservableList<Tarefa> tarefas =
            FXCollections.observableArrayList();

    @FXML
    private TableView<Tarefa> tabelaTarefas;

    @FXML
    private TableColumn<Tarefa, Long> colId;

    @FXML
    private TableColumn<Tarefa, String> colTitulo;

    @FXML
    private TableColumn<Tarefa, String> colDescricao;

    @FXML
    private TableColumn<Tarefa, String> colPrioridade;

    @FXML
    private TableColumn<Tarefa, String> colStatus;

    @FXML
    private Label lblTotalTarefas;

    @FXML
    private Button btnConcluir;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnExcluir;

    public TarefaController(SqliteTarefaRepository repository) {
        this(repository, TarefaController::confirmarExclusaoComDialogo);
    }

    public TarefaController(
            SqliteTarefaRepository repository,
            Predicate<Tarefa> confirmacaoExclusao) {

        this.repository = Objects.requireNonNull(
                repository,
                "O repositório não pode ser nulo."
        );

        this.confirmacaoExclusao = Objects.requireNonNull(
                confirmacaoExclusao,
                "A confirmação de exclusão não pode ser nula."
        );
    }

    @FXML
    private void initialize() {

        configurarColunas();

        tabelaTarefas.setItems(tarefas);

        tabelaTarefas.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, atual) ->
                        atualizarEstadoBotoes()
                );

        atualizarEstadoBotoes();

        carregarTarefas();
    }

    private void configurarColunas() {

        colId.setCellValueFactory(dados ->
                new ReadOnlyObjectWrapper<>(
                        dados.getValue().getId()
                )
        );

        colTitulo.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(
                        dados.getValue().getTitulo()
                )
        );

        colDescricao.setCellValueFactory(dados ->
                new ReadOnlyStringWrapper(
                        Objects.toString(
                                dados.getValue().getDescricao(),
                                ""
                        )
                )
        );

        colPrioridade.setCellValueFactory(dados -> {

            Tarefa tarefa = dados.getValue();

            String prioridade = tarefa instanceof TarefaPrioritaria tp
                    ? tp.getPrioridade()
                    : "Sem prioridade";

            return new ReadOnlyStringWrapper(prioridade);
        });

        colStatus.setCellValueFactory(dados -> {

            String status = dados.getValue().isConcluida()
                    ? "Concluída"
                    : "Pendente";

            return new ReadOnlyStringWrapper(status);
        });
    }

    private void carregarTarefas() {

        try {

            tabelaTarefas.getSelectionModel().clearSelection();

            tarefas.setAll(repository.listarTodos());

            atualizarContador();

            atualizarEstadoBotoes();

        } catch (SQLException erro) {

            mostrarErro(
                    "Não foi possível carregar as tarefas.",
                    erro
            );
        }
    }

    private void atualizarContador() {

        int quantidade = tarefas.size();

        lblTotalTarefas.setText(
                quantidade == 1
                        ? "1 tarefa"
                        : quantidade + " tarefas"
        );
    }

    private void atualizarEstadoBotoes() {

        Tarefa selecionada =
                tabelaTarefas.getSelectionModel().getSelectedItem();

        boolean semSelecao = selecionada == null;

        btnConcluir.setDisable(
                semSelecao || selecionada.isConcluida()
        );

        btnEditar.setDisable(semSelecao);

        btnExcluir.setDisable(semSelecao);
    }

    @FXML
    private void handleNovaTarefa() {

        abrirDialogo(null).ifPresent(this::salvarNovaTarefa);
    }

    @FXML
    private void handleEditar() {

        Tarefa selecionada =
                tabelaTarefas.getSelectionModel().getSelectedItem();

        if (selecionada == null) {
            return;
        }

        abrirDialogo(selecionada).ifPresent(this::atualizarTarefa);
    }

    @FXML
    private void handleConcluir() {

        Tarefa selecionada =
                tabelaTarefas.getSelectionModel().getSelectedItem();

        if (selecionada == null
                || selecionada.getId() == null
                || selecionada.isConcluida()) {
            return;
        }

        boolean estadoOriginal = selecionada.isConcluida();

        selecionada.setConcluida(true);

        try {

            boolean atualizada = repository.atualizar(selecionada);

            if (!atualizada) {
                mostrarAviso("A tarefa não foi encontrada no banco de dados.");
            }

            carregarTarefas();

        } catch (SQLException erro) {
            // Restaura o estado original da tarefa.
            selecionada.setConcluida(estadoOriginal);

            // Atualiza a representação visual da tabela.
            tabelaTarefas.refresh();

            // Reavalia os estados dos botões.
            atualizarEstadoBotoes();

            mostrarErro(
                    "Não foi possível concluir a tarefa.",
                    erro
            );
        }
    }

    @FXML
    private void handleExcluir() {

        Tarefa selecionada =
                tabelaTarefas.getSelectionModel().getSelectedItem();

        if (selecionada == null) {
            return;
        }

        if (selecionada.getId() == null) {
            mostrarAviso("A tarefa não possui um identificador válido.");
            return;
        }

        if (!confirmacaoExclusao.test(selecionada)) {
            return;
        }

        try {

            boolean excluida =
                    repository.excluir(selecionada.getId());

            if (!excluida) {
                mostrarAviso("A tarefa não foi encontrada no banco de dados.");
            }

            carregarTarefas();

        } catch (SQLException erro) {

            mostrarErro(
                    "Não foi possível excluir a tarefa.",
                    erro
            );
        }
    }

    private Optional<Tarefa> abrirDialogo(Tarefa existente) {

        Dialog<Tarefa> dialogo = new Dialog<>();

        dialogo.setTitle(
                existente == null
                        ? "Nova tarefa"
                        : "Editar tarefa"
        );

        dialogo.setHeaderText(
                existente == null
                        ? "Informe os dados da nova tarefa."
                        : "Atualize as informações da tarefa."
        );

        ButtonType botaoSalvar = new ButtonType(
                "Salvar",
                ButtonBar.ButtonData.OK_DONE
        );

        dialogo.getDialogPane()
                .getButtonTypes()
                .addAll(botaoSalvar, ButtonType.CANCEL);

        TextField campoTitulo = new TextField();

        campoTitulo.setPromptText("Título da tarefa");

        TextArea campoDescricao = new TextArea();

        campoDescricao.setPromptText("Descrição (opcional)");
        campoDescricao.setPrefRowCount(4);
        campoDescricao.setWrapText(true);

        ComboBox<String> campoPrioridade = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Sem prioridade",
                        "Alta",
                        "Média",
                        "Baixa"
                )
        );

        campoPrioridade.setMaxWidth(Double.MAX_VALUE);

        campoPrioridade.setValue("Sem prioridade");

        if (existente != null) {

            campoTitulo.setText(existente.getTitulo());

            campoDescricao.setText(
                    existente.getDescricao()
            );

            if (existente instanceof TarefaPrioritaria tp) {
                campoPrioridade.setValue(tp.getPrioridade());
            }
        }

        GridPane formulario = new GridPane();

        formulario.setHgap(12);
        formulario.setVgap(12);
        formulario.setPadding(new Insets(15));

        formulario.addRow(
                0,
                new Label("Título:"),
                campoTitulo
        );

        formulario.addRow(
                1,
                new Label("Descrição:"),
                campoDescricao
        );

        formulario.addRow(
                2,
                new Label("Prioridade:"),
                campoPrioridade
        );

        GridPane.setHgrow(campoTitulo, Priority.ALWAYS);
        GridPane.setHgrow(campoDescricao, Priority.ALWAYS);

        dialogo.getDialogPane().setContent(formulario);

        dialogo.getDialogPane().setPrefWidth(460);

        Node acaoSalvar =
                dialogo.getDialogPane().lookupButton(botaoSalvar);

        acaoSalvar.addEventFilter(ActionEvent.ACTION, evento -> {

            if (campoTitulo.getText() == null
                    || campoTitulo.getText().isBlank()) {

                evento.consume();

                mostrarAviso("O título da tarefa é obrigatório.");

                campoTitulo.requestFocus();
            }
        });

        dialogo.setResultConverter(botao -> {

            if (!botaoSalvar.equals(botao)) {
                return null;
            }

            String titulo = campoTitulo.getText();

            String descricao = campoDescricao.getText();

            String prioridade = campoPrioridade.getValue();

            Tarefa tarefa;

            if ("Sem prioridade".equals(prioridade)) {

                tarefa = new Tarefa(titulo, descricao);

            } else {

                tarefa = new TarefaPrioritaria(
                        titulo,
                        descricao,
                        prioridade
                );
            }

            if (existente != null) {

                tarefa.setId(existente.getId());

                tarefa.setConcluida(existente.isConcluida());
            }

            return tarefa;
        });

        if (tabelaTarefas.getScene() != null) {

            dialogo.initOwner(
                    tabelaTarefas.getScene().getWindow()
            );
        }

        dialogo.setResizable(true);

        return dialogo.showAndWait();
    }

    private void salvarNovaTarefa(Tarefa tarefa) {

        try {

            repository.salvar(tarefa);

            carregarTarefas();

        } catch (SQLException erro) {

            mostrarErro(
                    "Não foi possível salvar a tarefa.",
                    erro
            );
        }
    }

    private void atualizarTarefa(Tarefa tarefa) {

        try {

            boolean atualizada = repository.atualizar(tarefa);

            if (!atualizada) {
                mostrarAviso("A tarefa não foi encontrada no banco de dados.");
            }

            carregarTarefas();

        } catch (SQLException erro) {

            mostrarErro(
                    "Não foi possível atualizar a tarefa.",
                    erro
            );
        }
    }

    private void mostrarAviso(String mensagem) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);

        alerta.setTitle("Atenção");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);

        alerta.showAndWait();
    }

    private void mostrarErro(String mensagem, Exception erro) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Erro");
        alerta.setHeaderText(mensagem);
        alerta.setContentText(erro.getMessage());

        alerta.showAndWait();
    }

    private static boolean confirmarExclusaoComDialogo(
            Tarefa tarefa) {

        Alert confirmacao = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacao.setTitle("Excluir tarefa");

        confirmacao.setHeaderText(
                "Deseja realmente excluir esta tarefa?"
        );

        confirmacao.setContentText(
                tarefa.getTitulo()
        );

        return confirmacao.showAndWait()
                .filter(ButtonType.OK::equals)
                .isPresent();
    }
}

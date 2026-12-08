package app;

import controller.TarefaController;
import database.DatabaseConnection;
import database.DatabaseInitializer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.SqliteTarefaRepository;

public class MainApplication extends Application {

    private Connection connection;

    @Override
    public void start(Stage stage) throws Exception {

        // 1. Define o diretório de armazenamento do banco.
        Path diretorioBanco = Path.of(
                System.getProperty("user.home"),
                ".taskmanager"
        );

        Files.createDirectories(diretorioBanco);

        Path arquivoBanco =
                diretorioBanco.resolve("taskmanager.db");

        // 2. Estabelece a conexão SQLite.
        DatabaseConnection databaseConnection =
                new DatabaseConnection(arquivoBanco.toString());

        connection = databaseConnection.getConnection();

        // 3. Inicializa a estrutura do banco.
        DatabaseInitializer initializer =
                new DatabaseInitializer();

        initializer.initialize(connection);

        // 4. Instancia o repositório.
        SqliteTarefaRepository repository =
                new SqliteTarefaRepository(connection);

        // 5. Carrega a interface FXML.
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/main-view.fxml")
        );

        // 6. Injeta o repositório no Controller.
        loader.setControllerFactory(tipo -> {

            if (tipo == TarefaController.class) {
                return new TarefaController(repository);
            }

            throw new IllegalArgumentException(
                    "Controller não reconhecido: "
                    + tipo.getName()
            );
        });

        Parent root = loader.load();

        // 7. Configura a cena.
        Scene scene = new Scene(root);

        var css = getClass().getResource("/css/styles.css");

        if (css == null) {
            throw new IllegalStateException(
                    "Arquivo CSS não encontrado."
            );
        }

        scene.getStylesheets().add(
                css.toExternalForm()
        );

        // 8. Configura a janela.
        stage.setTitle("TaskManager");

        stage.setMinWidth(850);
        stage.setMinHeight(550);

        stage.setScene(scene);

        stage.show();
    }

    @Override
    public void stop() throws Exception {

        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

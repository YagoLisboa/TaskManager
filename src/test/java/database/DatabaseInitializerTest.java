package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseInitializerTest {

    @Test
    void deveCriarTabelaDeTarefasComColunasEsperadas()
            throws Exception {

        try (Connection connection =
                DriverManager.getConnection("jdbc:sqlite::memory:")) {

            DatabaseInitializer initializer =
                    new DatabaseInitializer();

            initializer.initialize(connection);

            Set<String> colunas = new HashSet<>();

            try (Statement statement = connection.createStatement();
                 ResultSet resultado =
                         statement.executeQuery("PRAGMA table_info(tarefas)")) {

                while (resultado.next()) {
                    colunas.add(resultado.getString("name"));
                }
            }

            assertEquals(
                    Set.of("id", "titulo", "descricao",
                           "concluida", "prioridade"),
                    colunas
            );
        }
    }
}

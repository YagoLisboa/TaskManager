package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public void initialize(Connection connection)
            throws SQLException {

        String sql = """
            CREATE TABLE IF NOT EXISTS tarefas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT NOT NULL,
                descricao TEXT,
                concluida INTEGER NOT NULL DEFAULT 0
                    CHECK (concluida IN (0, 1)),
                prioridade TEXT
                    CHECK (
                        prioridade IS NULL OR
                        prioridade IN ('Alta', 'Média', 'Baixa')
                    )
            )
            """;

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }
}

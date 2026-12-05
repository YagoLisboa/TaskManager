package database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @TempDir
    Path diretorioTemporario;

    @Test
    void deveCriarArquivoDoBancoAoAbrirConexao()
            throws Exception {

        Path caminhoBanco =
                diretorioTemporario.resolve("taskmanager.db");

        DatabaseConnection databaseConnection =
                new DatabaseConnection(caminhoBanco.toString());

        try (Connection connection =
                databaseConnection.getConnection()) {

            assertNotNull(connection);
            assertFalse(connection.isClosed());
            assertTrue(Files.exists(caminhoBanco));
        }
    }
}

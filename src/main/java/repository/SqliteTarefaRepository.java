package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import model.Tarefa;
import model.TarefaPrioritaria;

public class SqliteTarefaRepository {

    private final Connection connection;

    public SqliteTarefaRepository(Connection connection) {
        this.connection = Objects.requireNonNull(
                connection,
                "A conexão não pode ser nula."
        );
    }

    public void salvar(Tarefa tarefa) throws SQLException {

        if (tarefa == null) {
            throw new IllegalArgumentException(
                    "A tarefa não pode ser nula."
            );
        }

        String sql = """
            INSERT INTO tarefas (
                titulo,
                descricao,
                concluida,
                prioridade
            ) VALUES (?, ?, ?, ?)
            """;

        String prioridade = extrairPrioridade(tarefa);

        try (PreparedStatement statement =
                connection.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )) {

            statement.setString(1, tarefa.getTitulo());
            statement.setString(2, tarefa.getDescricao());
            statement.setInt(3, tarefa.isConcluida() ? 1 : 0);
            statement.setString(4, prioridade);

            statement.executeUpdate();

            try (ResultSet chaves = statement.getGeneratedKeys()) {

                if (chaves.next()) {
                    tarefa.setId(chaves.getLong(1));
                } else {
                    throw new SQLException(
                            "Nao foi possivel recuperar o ID da tarefa."
                    );
                }
            }
        }
    }

    public List<Tarefa> listarTodos() throws SQLException {

        List<Tarefa> tarefas = new ArrayList<>();

        String sql = """
            SELECT id, titulo, descricao, concluida, prioridade
            FROM tarefas
            ORDER BY id
            """;

        try (PreparedStatement statement =
                connection.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            while (resultado.next()) {

                Long id = resultado.getLong("id");
                String titulo = resultado.getString("titulo");
                String descricao = resultado.getString("descricao");
                boolean concluida =
                        resultado.getInt("concluida") == 1;
                String prioridade =
                        resultado.getString("prioridade");

                Tarefa tarefa;

                if (prioridade != null) {
                    tarefa = new TarefaPrioritaria(
                            titulo,
                            descricao,
                            prioridade
                    );
                } else {
                    tarefa = new Tarefa(titulo, descricao);
                }

                tarefa.setId(id);
                tarefa.setConcluida(concluida);

                tarefas.add(tarefa);
            }
        }

        return tarefas;
    }

    public boolean atualizar(Tarefa tarefa) throws SQLException {

        if (tarefa == null || tarefa.getId() == null) {
            throw new IllegalArgumentException(
                    "A tarefa deve possuir um identificador."
            );
        }

        String sql = """
            UPDATE tarefas
            SET titulo = ?,
                descricao = ?,
                concluida = ?,
                prioridade = ?
            WHERE id = ?
            """;

        String prioridade = extrairPrioridade(tarefa);

        try (PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setString(1, tarefa.getTitulo());
            statement.setString(2, tarefa.getDescricao());
            statement.setInt(3, tarefa.isConcluida() ? 1 : 0);
            statement.setString(4, prioridade);
            statement.setLong(5, tarefa.getId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean excluir(long id) throws SQLException {

        String sql = """
            DELETE FROM tarefas
            WHERE id = ?
            """;

        try (PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    private String extrairPrioridade(Tarefa tarefa) {

        if (tarefa instanceof TarefaPrioritaria tarefaPrioritaria) {
            return tarefaPrioritaria.getPrioridade();
        }

        return null;
    }
}

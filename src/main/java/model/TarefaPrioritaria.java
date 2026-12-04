package model;

import java.util.Locale;

public class TarefaPrioritaria extends Tarefa {

    private String prioridade;

    public TarefaPrioritaria(
            String titulo,
            String descricao,
            String prioridade) {

        super(titulo, descricao);
        setPrioridade(prioridade);
    }

    public String getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(String prioridade) {

        if (prioridade == null || prioridade.isBlank()) {
            throw new IllegalArgumentException(
                    "A prioridade não pode ser nula ou vazia."
            );
        }

        String prioridadeNormalizada =
                prioridade.trim().toLowerCase(Locale.ROOT);

        switch (prioridadeNormalizada) {
            case "alta" ->
                this.prioridade = "Alta";

            case "media", "média" ->
                this.prioridade = "Média";

            case "baixa" ->
                this.prioridade = "Baixa";

            default ->
                throw new IllegalArgumentException(
                        "Prioridade inválida: " + prioridade
                );
        }
    }

    @Override
    public String toString() {
        return super.toString()
                + " [Prioridade: " + prioridade + "]";
    }
}

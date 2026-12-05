package model;

public class Tarefa {

    private String titulo;
    private String descricao;
    private boolean concluida;
    private Long id;

    public Tarefa(String titulo, String descricao) {
        setTitulo(titulo);
        this.descricao = descricao;
        this.concluida = false;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {

        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException(
                "O título da tarefa não pode ser nulo ou vazio."
            );
        }

        this.titulo = titulo.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isConcluida() {
        return concluida;
    }

    public void setConcluida(boolean concluida) {
        this.concluida = concluida;
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String toString() {
        String status = concluida ? "[Concluída]" : "[Pendente]";
        return status + " " + titulo + " - " + descricao;
    }
}

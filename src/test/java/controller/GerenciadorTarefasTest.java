package controller;

import java.util.ArrayList;
import java.util.List;
import model.Tarefa;
import model.TarefaPrioritaria;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GerenciadorTarefasTest {

    @Test
    void deveAdicionarTarefaComum() {

        GerenciadorTarefas<Tarefa> gerenciador =
                new GerenciadorTarefas<>();

        Tarefa tarefa = new Tarefa("Estudar Java", null);

        gerenciador.adicionar(tarefa);

        assertEquals(1, gerenciador.listar().size());
        assertSame(tarefa, gerenciador.listar().get(0));
    }

    @Test
    void deveGerenciarTarefasPrioritarias() {

        GerenciadorTarefas<TarefaPrioritaria> gerenciador =
                new GerenciadorTarefas<>();

        TarefaPrioritaria tarefa = new TarefaPrioritaria(
                "Entregar projeto",
                null,
                "Alta"
        );

        gerenciador.adicionar(tarefa);

        TarefaPrioritaria recuperada =
                gerenciador.listar().get(0);

        assertSame(tarefa, recuperada);
        assertEquals("Alta", recuperada.getPrioridade());
    }

    @Test
    void deveRejeitarTarefaNula() {

        GerenciadorTarefas<Tarefa> gerenciador =
                new GerenciadorTarefas<>();

        assertThrows(
                IllegalArgumentException.class,
                () -> gerenciador.adicionar(null)
        );
    }

    @Test
    void deveImportarListaDeSubtipos() {

        GerenciadorTarefas<Tarefa> gerenciador =
                new GerenciadorTarefas<>();

        List<TarefaPrioritaria> prioritarias = List.of(
                new TarefaPrioritaria("Primeira", null, "Alta"),
                new TarefaPrioritaria("Segunda", null, "Baixa")
        );

        gerenciador.importar(prioritarias);

        assertEquals(2, gerenciador.listar().size());
        assertSame(
                prioritarias.get(0),
                gerenciador.listar().get(0)
        );
    }

    @Test
    void deveExportarParaListaDeSupertipo() {

        GerenciadorTarefas<TarefaPrioritaria> gerenciador =
                new GerenciadorTarefas<>();

        TarefaPrioritaria tarefa =
                new TarefaPrioritaria("Projeto", null, "Alta");

        gerenciador.adicionar(tarefa);

        List<Tarefa> destino = new ArrayList<>();

        gerenciador.exportarPara(destino);

        assertEquals(1, destino.size());
        assertSame(tarefa, destino.get(0));
    }

    @Test
    void deveContarElementosDeListaComTipoDesconhecido() {

        assertEquals(
                3,
                GerenciadorTarefas.contarElementos(
                        List.of("A", "B", "C")
                )
        );

        assertEquals(
                2,
                GerenciadorTarefas.contarElementos(
                        List.of(10, 20)
                )
        );
    }

    @Test
    void deveProtegerListaContraAlteracoesExternas() {

        GerenciadorTarefas<Tarefa> gerenciador =
                new GerenciadorTarefas<>();

        gerenciador.adicionar(
                new Tarefa("Estudar", null)
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> gerenciador.listar().clear()
        );
    }

    @Test
    void devePermitirImportarSuaPropriaListaSemModificarColecaoDuranteIteracao() {

        GerenciadorTarefas<Tarefa> gerenciador =
                new GerenciadorTarefas<>();

        Tarefa primeira = new Tarefa("Primeira", null);
        Tarefa segunda = new Tarefa("Segunda", null);

        gerenciador.adicionar(primeira);
        gerenciador.adicionar(segunda);

        gerenciador.importar(gerenciador.listar());

        assertEquals(4, gerenciador.listar().size());

        assertSame(primeira, gerenciador.listar().get(0));
        assertSame(segunda, gerenciador.listar().get(1));
        assertSame(primeira, gerenciador.listar().get(2));
        assertSame(segunda, gerenciador.listar().get(3));
    }

    @Test
    void deveRejeitarImportacaoComTarefaNulaSemModificarGerenciador() {

        GerenciadorTarefas<Tarefa> gerenciador =
                new GerenciadorTarefas<>();

        gerenciador.adicionar(
                new Tarefa("Existente", null)
        );

        List<Tarefa> origem = new ArrayList<>();

        origem.add(new Tarefa("Primeira", null));
        origem.add(null);
        origem.add(new Tarefa("Terceira", null));

        assertThrows(
                IllegalArgumentException.class,
                () -> gerenciador.importar(origem)
        );

        assertEquals(1, gerenciador.listar().size());

        assertEquals(
                "Existente",
                gerenciador.listar().get(0).getTitulo()
        );
    }

    @Test
    void deveRejeitarListaDeOrigemNula() {

        GerenciadorTarefas<Tarefa> gerenciador =
                new GerenciadorTarefas<>();

        assertThrows(
                IllegalArgumentException.class,
                () -> gerenciador.importar(null)
        );

        assertTrue(gerenciador.listar().isEmpty());
    }
}

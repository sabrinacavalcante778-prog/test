package br.com.techflow.tarefas.service;

import br.com.techflow.tarefas.model.Prioridade;
import br.com.techflow.tarefas.model.StatusTarefa;
import br.com.techflow.tarefas.model.Tarefa;
import br.com.techflow.tarefas.repository.TarefaRepository;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TarefaServiceTest {

    @TempDir
    Path tempDir;

    private TarefaService service;

    @BeforeEach
    void setUp() {
        Path arquivoTeste = tempDir.resolve("tarefas-test.json");
        service = new TarefaService(new TarefaRepository(arquivoTeste));
    }

    @Test
    void deveCriarTarefaValida() {
        Tarefa nova = new Tarefa(null, "Separar carga", "Pedido #102", Prioridade.ALTA, StatusTarefa.A_FAZER);
        Tarefa criada = service.criar(nova);

        assertNotNull(criada.getId());
        assertEquals("Separar carga", criada.getTitulo());
        assertEquals(Prioridade.ALTA, criada.getPrioridade());
    }

    @Test
    void deveFalharQuandoTituloEstiverVazio() {
        Tarefa invalida = new Tarefa(null, "   ", "Sem titulo", Prioridade.MEDIA, StatusTarefa.A_FAZER);
        assertThrows(IllegalArgumentException.class, () -> service.criar(invalida));
    }

    @Test
    void deveAtualizarStatusDaTarefa() {
        Tarefa criada = service.criar(new Tarefa(null, "Roteirizar", "", Prioridade.MEDIA, StatusTarefa.A_FAZER));
        Tarefa atualizacao = new Tarefa(null, "Roteirizar", "Rota sul", Prioridade.ALTA, StatusTarefa.EM_PROGRESSO);

        Tarefa atualizada = service.atualizar(criada.getId(), atualizacao);
        assertEquals(StatusTarefa.EM_PROGRESSO, atualizada.getStatus());
        assertEquals(Prioridade.ALTA, atualizada.getPrioridade());
    }

    @Test
    void deveExcluirTarefaExistente() {
        Tarefa criada = service.criar(new Tarefa(null, "Conferir nota", "", Prioridade.BAIXA, StatusTarefa.A_FAZER));
        service.excluir(criada.getId());

        assertEquals(0, service.listarTodas().size());
    }
}
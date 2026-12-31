package br.com.techflow.tarefas.service;

import br.com.techflow.tarefas.model.Prioridade;
import br.com.techflow.tarefas.model.StatusTarefa;
import br.com.techflow.tarefas.model.Tarefa;
import br.com.techflow.tarefas.repository.TarefaRepository;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes unitários do TarefaService (CRUD e regras de negócio).
 *
 * Cada teste usa um arquivo JSON temporário (@TempDir), apagado
 * automaticamente ao final, para não alterar o tarefas.json real.
 */
class TarefaServiceTest {

    @TempDir
    Path tempDir;

    private Path arquivoTeste;
    private TarefaService service;

    @BeforeEach
    void setUp() {
        arquivoTeste = tempDir.resolve("tarefas-test.json");
        service = new TarefaService(new TarefaRepository(arquivoTeste));
    }

    // ===================== CREATE =====================

    @Test
    @DisplayName("Deve criar uma tarefa válida e gerar ID")
    void deveCriarTarefaValida() {
        Tarefa nova = new Tarefa(null, "Separar carga", "Pedido #102", Prioridade.ALTA, StatusTarefa.A_FAZER);
        Tarefa criada = service.criar(nova);

        assertNotNull(criada.getId());
        assertEquals("Separar carga", criada.getTitulo());
        assertEquals(Prioridade.ALTA, criada.getPrioridade());
    }

    @Test
    @DisplayName("Deve remover espaços extras do título ao criar")
    void deveRemoverEspacosDoTitulo() {
        Tarefa criada = service.criar(new Tarefa(null, "  Separar carga  ", "", Prioridade.ALTA, StatusTarefa.A_FAZER));

        assertEquals("Separar carga", criada.getTitulo());
    }

    @Test
    @DisplayName("Deve rejeitar tarefa com título em branco")
    void deveFalharQuandoTituloEstiverVazio() {
        Tarefa invalida = new Tarefa(null, "   ", "Sem titulo", Prioridade.MEDIA, StatusTarefa.A_FAZER);

        assertThrows(IllegalArgumentException.class, () -> service.criar(invalida));
    }

    @Test
    @DisplayName("Deve rejeitar tarefa com título nulo")
    void deveFalharQuandoTituloForNulo() {
        Tarefa invalida = new Tarefa(null, null, "Sem titulo", Prioridade.MEDIA, StatusTarefa.A_FAZER);

        assertThrows(IllegalArgumentException.class, () -> service.criar(invalida));
        assertTrue(service.listarTodas().isEmpty(), "Nenhuma tarefa inválida deve ser salva");
    }

    @Test
    @DisplayName("Deve assumir prioridade MEDIA quando não informada")
    void deveAplicarPrioridadePadrao() {
        Tarefa criada = service.criar(new Tarefa(null, "Roteirizar", "", null, StatusTarefa.A_FAZER));

        assertEquals(Prioridade.MEDIA, criada.getPrioridade());
    }

    @Test
    @DisplayName("Deve assumir status A_FAZER quando não informado")
    void deveAplicarStatusPadrao() {
        Tarefa criada = service.criar(new Tarefa(null, "Conferir estoque", "", Prioridade.BAIXA, null));

        assertEquals(StatusTarefa.A_FAZER, criada.getStatus());
    }

    // ===================== READ =====================

    @Test
    @DisplayName("Deve filtrar somente tarefas da prioridade informada")
    void deveFiltrarPorPrioridade() {
        service.criar(new Tarefa(null, "Urgente 1", "", Prioridade.ALTA, null));
        service.criar(new Tarefa(null, "Comum", "", Prioridade.BAIXA, null));
        service.criar(new Tarefa(null, "Urgente 2", "", Prioridade.ALTA, null));

        List<Tarefa> resultado = service.listarPorPrioridade(Prioridade.ALTA);

        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().allMatch(t -> t.getPrioridade() == Prioridade.ALTA));
    }

    // ===================== UPDATE =====================

    @Test
    @DisplayName("Deve atualizar status e prioridade da tarefa")
    void deveAtualizarStatusDaTarefa() {
        Tarefa criada = service.criar(new Tarefa(null, "Roteirizar", "", Prioridade.MEDIA, StatusTarefa.A_FAZER));
        Tarefa atualizacao = new Tarefa(null, "Roteirizar", "Rota sul", Prioridade.ALTA, StatusTarefa.EM_PROGRESSO);

        Tarefa atualizada = service.atualizar(criada.getId(), atualizacao);

        assertEquals(StatusTarefa.EM_PROGRESSO, atualizada.getStatus());
        assertEquals(Prioridade.ALTA, atualizada.getPrioridade());
    }

    // ===================== DELETE =====================

    @Test
    @DisplayName("Deve excluir uma tarefa existente")
    void deveExcluirTarefaExistente() {
        Tarefa criada = service.criar(new Tarefa(null, "Conferir nota", "", Prioridade.BAIXA, StatusTarefa.A_FAZER));

        service.excluir(criada.getId());

        assertEquals(0, service.listarTodas().size());
    }

    @Test
    @DisplayName("Deve lançar erro ao excluir tarefa inexistente")
    void deveFalharAoExcluirTarefaInexistente() {
        assertThrows(IllegalArgumentException.class, () -> service.excluir(999L));
    }

    // ============ PERSISTÊNCIA (mudança de escopo) ============

    @Test
    @DisplayName("Deve manter as tarefas salvas após reiniciar o sistema")
    void deveManterTarefasAposReiniciar() {
        Tarefa criada = service.criar(new Tarefa(null, "Limpar almoxarifado", "", Prioridade.MEDIA, null));

        // Simula o reinício: um novo repositório lê o mesmo arquivo JSON
        TarefaRepository reiniciado = new TarefaRepository(arquivoTeste);

        assertTrue(reiniciado.buscarPorId(criada.getId()).isPresent());
        assertEquals("Limpar almoxarifado", reiniciado.buscarPorId(criada.getId()).get().getTitulo());
    }
}
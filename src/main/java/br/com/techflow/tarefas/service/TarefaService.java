package br.com.techflow.tarefas.service;

import br.com.techflow.tarefas.model.Prioridade;
import br.com.techflow.tarefas.model.StatusTarefa;
import br.com.techflow.tarefas.model.Tarefa;
import br.com.techflow.tarefas.repository.TarefaRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Camada de regras de negócio e validações do CRUD de tarefas.
 */
@Service
public class TarefaService {

    private final TarefaRepository repository;

    // Injeção de dependência via construtor (boa prática no Spring)
    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    public List<Tarefa> listarTodas() {
        return repository.listarTodas();
    }

    public List<Tarefa> listarPorPrioridade(Prioridade prioridade) {
        return repository.listarTodas().stream()
                .filter(t -> t.getPrioridade() == prioridade)
                .toList();
    }

    public Tarefa buscarPorId(Long id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada com id: " + id));
    }

    public Tarefa criar(Tarefa tarefa) {
        validarTitulo(tarefa.getTitulo());
        tarefa.setTitulo(tarefa.getTitulo().trim());

        // Define valores padrão caso o cliente não envie prioridade ou status
        if (tarefa.getPrioridade() == null) {
            tarefa.setPrioridade(Prioridade.MEDIA);
        }
        if (tarefa.getStatus() == null) {
            tarefa.setStatus(StatusTarefa.A_FAZER);
        }

        tarefa.setId(null); // garante que sempre gere um novo ID na criação
        return repository.salvar(tarefa);
    }

    public Tarefa atualizar(Long id, Tarefa dadosAtualizados) {
        Tarefa existente = buscarPorId(id);
        validarTitulo(dadosAtualizados.getTitulo());

        existente.setTitulo(dadosAtualizados.getTitulo().trim());
        existente.setDescricao(dadosAtualizados.getDescricao());

        if (dadosAtualizados.getPrioridade() != null) {
            existente.setPrioridade(dadosAtualizados.getPrioridade());
        }
        if (dadosAtualizados.getStatus() != null) {
            existente.setStatus(dadosAtualizados.getStatus());
        }

        return repository.salvar(existente);
    }

    public void excluir(Long id) {
        boolean removida = repository.excluir(id);
        if (!removida) {
            throw new IllegalArgumentException("Não foi possível excluir: tarefa não encontrada com id: " + id);
        }
    }

    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título da tarefa é obrigatório.");
        }
    }
}
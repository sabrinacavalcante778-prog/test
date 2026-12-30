package br.com.techflow.tarefas.repository;

import br.com.techflow.tarefas.model.Tarefa;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class TarefaRepository {

    // Map thread-safe para evitar problemas quando várias requisições chegam juntas
    private final Map<Long, Tarefa> banco = new ConcurrentHashMap<>();
    private final AtomicLong geradorId = new AtomicLong(1);

    public List<Tarefa> listarTodas() {
        return new ArrayList<>(banco.values());
    }

    public Optional<Tarefa> buscarPorId(Long id) {
        return Optional.ofNullable(banco.get(id));
    }

    public Tarefa salvar(Tarefa tarefa) {
        if (tarefa.getId() == null) {
            tarefa.setId(geradorId.getAndIncrement());
        }
        banco.put(tarefa.getId(), tarefa);
        return tarefa;
    }

    public boolean excluir(Long id) {
        return banco.remove(id) != null;
    }
}
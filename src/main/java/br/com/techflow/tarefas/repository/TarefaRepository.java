package br.com.techflow.tarefas.repository;

import br.com.techflow.tarefas.model.Tarefa;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Repositório que mantém as tarefas em memória e salva automaticamente em arquivo JSON.
 */
@Repository
public class TarefaRepository {

    private final Map<Long, Tarefa> banco = new ConcurrentHashMap<>();
    private final AtomicLong geradorId = new AtomicLong(1);
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final Path arquivo;

    // Construtor padrão usado pelo Spring (salva em tarefas.json na raiz do projeto)
    public TarefaRepository() {
        this(Path.of("tarefas.json"));
    }

    // Construtor alternativo útil para testes unitários isolados
    public TarefaRepository(Path arquivo) {
        this.arquivo = arquivo;
        carregarDoArquivo();
    }

    public List<Tarefa> listarTodas() {
        return new ArrayList<>(banco.values());
    }

    public Optional<Tarefa> buscarPorId(Long id) {
        return Optional.ofNullable(banco.get(id));
    }

    public synchronized Tarefa salvar(Tarefa tarefa) {
        if (tarefa.getId() == null) {
            tarefa.setId(geradorId.getAndIncrement());
        }
        banco.put(tarefa.getId(), tarefa);
        salvarNoArquivo();
        return tarefa;
    }

    public synchronized boolean excluir(Long id) {
        boolean removida = banco.remove(id) != null;
        if (removida) {
            salvarNoArquivo();
        }
        return removida;
    }

    private void carregarDoArquivo() {
        if (!Files.exists(arquivo)) {
            return;
        }
        try {
            List<Tarefa> lista = mapper.readValue(arquivo.toFile(), new TypeReference<List<Tarefa>>() {});
            long maiorId = 0;
            for (Tarefa t : lista) {
                if (t.getId() != null) {
                    banco.put(t.getId(), t);
                    maiorId = Math.max(maiorId, t.getId());
                }
            }
            geradorId.set(maiorId + 1);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar tarefas do arquivo JSON: " + arquivo, e);
        }
    }

    private void salvarNoArquivo() {
        try {
            if (arquivo.getParent() != null) {
                Files.createDirectories(arquivo.getParent());
            }
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(arquivo.toFile(), new ArrayList<>(banco.values()));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar tarefas no arquivo JSON: " + arquivo, e);
        }
    }
}
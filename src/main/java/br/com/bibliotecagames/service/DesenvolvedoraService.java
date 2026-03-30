package br.com.bibliotecagames.service;

import br.com.bibliotecagames.model.Desenvolvedora;
import br.com.bibliotecagames.repository.DesenvolvedoraRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DesenvolvedoraService {

    private final DesenvolvedoraRepository repository;

    public DesenvolvedoraService(DesenvolvedoraRepository repository) {
        this.repository = repository;
    }

    public Desenvolvedora salvar(Desenvolvedora desenvolvedora) {
        return repository.save(desenvolvedora);
    }

    public List<Desenvolvedora> buscarTodas() {
        return repository.findAll();
    }

    public Desenvolvedora buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void excluir(Long id) {
        repository.deleteById(id);
    }
}

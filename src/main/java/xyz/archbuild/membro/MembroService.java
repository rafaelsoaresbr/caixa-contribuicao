package xyz.archbuild.membro;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class MembroService {

    private final MembroRepository membroRepository;

    MembroService(MembroRepository membroRepository) {
        this.membroRepository = membroRepository;
    }

    @Transactional(readOnly = true)
    public List<Membro> listar(Pageable pageable) {
        return membroRepository.findAllByOrderByNomeAsc(pageable).toList();
    }

    @Transactional(readOnly = true)
    public List<Membro> listarTodos() {
        return membroRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Membro> buscarPorId(Long id) {
        return membroRepository.findById(id);
    }

    @Transactional
    public Membro criar(String nome, @Nullable LocalDate dataNascimento) {
        var membro = new Membro(nome, dataNascimento);
        return membroRepository.saveAndFlush(membro);
    }

    @Transactional
    public Membro atualizar(Long id, String nome, @Nullable LocalDate dataNascimento) {
        var membro = membroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Membro não encontrado: " + id));
        membro.setNome(nome);
        membro.setDataNascimento(dataNascimento);
        return membroRepository.saveAndFlush(membro);
    }

    @Transactional
    public void excluir(Long id) {
        membroRepository.deleteById(id);
    }
}

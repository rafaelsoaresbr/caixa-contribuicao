package xyz.archbuild.despesa;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class DespesaService {

    private final DespesaRepository despesaRepository;

    DespesaService(DespesaRepository despesaRepository) {
        this.despesaRepository = despesaRepository;
    }

    @Transactional(readOnly = true)
    public List<Despesa> listar(Pageable pageable) {
        return despesaRepository.findAllByOrderByDataDesc(pageable).toList();
    }

    @Transactional(readOnly = true)
    public List<Despesa> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return despesaRepository.findByDataBetweenOrderByDataAsc(inicio, fim);
    }

    @Transactional(readOnly = true)
    public Optional<Despesa> buscarPorId(Long id) {
        return despesaRepository.findById(id);
    }

    @Transactional
    public Despesa criar(String descricao, LocalDate data, BigDecimal valor) {
        var despesa = new Despesa(descricao, data, valor);
        return despesaRepository.saveAndFlush(despesa);
    }

    @Transactional
    public Despesa atualizar(Long id, String descricao, LocalDate data, BigDecimal valor) {
        var despesa = despesaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Despesa não encontrada: " + id));
        despesa.setDescricao(descricao);
        despesa.setData(data);
        despesa.setValor(valor);
        return despesaRepository.saveAndFlush(despesa);
    }

    @Transactional
    public void excluir(Long id) {
        despesaRepository.deleteById(id);
    }
}

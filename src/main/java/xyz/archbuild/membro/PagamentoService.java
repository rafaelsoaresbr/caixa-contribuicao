package xyz.archbuild.membro;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import xyz.archbuild.configuracao.ConfiguracaoService;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final MembroRepository membroRepository;
    private final ConfiguracaoService configuracaoService;

    PagamentoService(PagamentoRepository pagamentoRepository, MembroRepository membroRepository,
                     ConfiguracaoService configuracaoService) {
        this.pagamentoRepository = pagamentoRepository;
        this.membroRepository = membroRepository;
        this.configuracaoService = configuracaoService;
    }

    @Transactional
    public Pagamento registrar(Long membroId, LocalDate dataPagamento, FormaPagamento formaPagamento,
                               YearMonth mesReferencia) {
        var membro = membroRepository.findById(membroId)
                .orElseThrow(() -> new IllegalArgumentException("Membro não encontrado: " + membroId));
        var existente = pagamentoRepository.findByMembroIdAndMesReferencia(membroId, mesReferencia);
        if (existente.isPresent()) {
            throw new IllegalArgumentException("Já existe pagamento para este membro no mês " + mesReferencia);
        }
        var pagamento = new Pagamento(membro, dataPagamento, formaPagamento, mesReferencia);
        return pagamentoRepository.saveAndFlush(pagamento);
    }

    @Transactional(readOnly = true)
    public boolean pagouNoMes(Long membroId, YearMonth mes) {
        return pagamentoRepository.findByMembroIdAndMesReferencia(membroId, mes).isPresent();
    }

    @Transactional(readOnly = true)
    public List<Pagamento> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return pagamentoRepository.findByDataPagamentoBetween(inicio, fim);
    }

    @Transactional(readOnly = true)
    public java.math.BigDecimal getValorMensalidade() {
        return configuracaoService.getValorMensalidade();
    }
}

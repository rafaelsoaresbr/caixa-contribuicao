package xyz.archbuild.extrato;

import xyz.archbuild.configuracao.ConfiguracaoService;
import xyz.archbuild.despesa.Despesa;
import xyz.archbuild.despesa.DespesaRepository;
import xyz.archbuild.membro.Pagamento;
import xyz.archbuild.membro.PagamentoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ExtratoService {

    private final PagamentoRepository pagamentoRepository;
    private final DespesaRepository despesaRepository;
    private final ConfiguracaoService configuracaoService;

    ExtratoService(PagamentoRepository pagamentoRepository, DespesaRepository despesaRepository,
                   ConfiguracaoService configuracaoService) {
        this.pagamentoRepository = pagamentoRepository;
        this.despesaRepository = despesaRepository;
        this.configuracaoService = configuracaoService;
    }

    @Transactional(readOnly = true)
    public ExtratoDTO calcularExtrato(YearMonth mes) {
        var valorMensalidade = configuracaoService.getValorMensalidade();
        var primeiroDiaMes = mes.atDay(1);
        var ultimoDiaMes = mes.atEndOfMonth();

        var pagamentosAnteriores = pagamentoRepository.findByDataPagamentoBefore(primeiroDiaMes);
        var despesasAnteriores = despesaRepository.findByDataBefore(primeiroDiaMes);

        var totalEntradasAnterior = pagamentosAnteriores.stream()
                .map(p -> valorMensalidade)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalSaidasAnterior = despesasAnteriores.stream()
                .map(Despesa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var saldoAnterior = totalEntradasAnterior.subtract(totalSaidasAnterior);

        var pagamentosMes = pagamentoRepository.findByDataPagamentoBetween(primeiroDiaMes, ultimoDiaMes);
        var despesasMes = despesaRepository.findByDataBetweenOrderByDataAsc(primeiroDiaMes, ultimoDiaMes);

        var entradas = pagamentosMes.stream()
                .map(p -> valorMensalidade)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var saidas = despesasMes.stream()
                .map(Despesa::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var movimentos = new ArrayList<MovimentoDTO>();
        for (var p : pagamentosMes) {
            movimentos.add(new MovimentoDTO(p.getDataPagamento(), "Mensalidade - " + p.getMembro().getNome(),
                    valorMensalidade, true));
        }
        for (var d : despesasMes) {
            movimentos.add(new MovimentoDTO(d.getData(), d.getDescricao(), d.getValor(), false));
        }
        movimentos.sort(Comparator.comparing(MovimentoDTO::data));

        var saldoFinal = saldoAnterior.add(entradas).subtract(saidas);

        return new ExtratoDTO(mes, saldoAnterior, entradas, saidas, movimentos, saldoFinal);
    }

    public record ExtratoDTO(YearMonth mes, BigDecimal saldoAnterior, BigDecimal entradas, BigDecimal saidas,
                            List<MovimentoDTO> movimentos, BigDecimal saldoFinal) {
    }

    public record MovimentoDTO(LocalDate data, String descricao, BigDecimal valor, boolean entrada) {
    }
}

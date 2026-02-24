package xyz.archbuild.dashboard;

import xyz.archbuild.membro.Membro;
import xyz.archbuild.membro.PagamentoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final xyz.archbuild.membro.MembroRepository membroRepository;
    private final PagamentoRepository pagamentoRepository;

    DashboardService(xyz.archbuild.membro.MembroRepository membroRepository,
                    PagamentoRepository pagamentoRepository) {
        this.membroRepository = membroRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional(readOnly = true)
    public List<MembroStatusPagamento> listarMembrosComStatusPagamento(YearMonth inicio, YearMonth fim) {
        var membros = membroRepository.findAll(org.springframework.data.domain.Sort.by("nome"));
        if (membros.isEmpty()) {
            return List.of();
        }

        var membroIds = membros.stream().map(m -> m.getId()).filter(Objects::nonNull).collect(Collectors.toSet());
        var mesesSet = new HashSet<YearMonth>();
        var mesesOrdenados = new ArrayList<YearMonth>();
        var mesAtual = inicio;
        while (!mesAtual.isAfter(fim)) {
            mesesSet.add(mesAtual);
            mesesOrdenados.add(mesAtual);
            mesAtual = mesAtual.plusMonths(1);
        }

        var pagamentos = pagamentoRepository.findByMembroIdInAndMesReferenciaIn(membroIds, mesesSet);
        var pagamentoPorMembroMes = new HashMap<Long, Set<YearMonth>>();
        for (var p : pagamentos) {
            if (p.getMembro().getId() != null) {
                pagamentoPorMembroMes
                        .computeIfAbsent(p.getMembro().getId(), k -> new HashSet<>())
                        .add(p.getMesReferencia());
            }
        }

        var resultado = new ArrayList<MembroStatusPagamento>();
        for (var membro : membros) {
            var id = membro.getId();
            Map<YearMonth, Boolean> status = new LinkedHashMap<>();
            for (var mes : mesesOrdenados) {
                boolean pagou = id != null && Optional.ofNullable(pagamentoPorMembroMes.get(id))
                        .map(s -> s.contains(mes))
                        .orElse(false);
                status.put(mes, pagou);
            }
            resultado.add(new MembroStatusPagamento(membro, status));
        }
        return resultado;
    }

    public record MembroStatusPagamento(Membro membro, Map<YearMonth, Boolean> statusPorMes) {
    }
}

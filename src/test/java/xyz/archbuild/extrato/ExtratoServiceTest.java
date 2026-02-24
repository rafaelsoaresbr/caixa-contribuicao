package xyz.archbuild.extrato;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import xyz.archbuild.configuracao.ConfiguracaoService;
import xyz.archbuild.despesa.DespesaService;
import xyz.archbuild.membro.MembroService;
import xyz.archbuild.membro.PagamentoService;
import xyz.archbuild.membro.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class ExtratoServiceTest {

    @Autowired
    ExtratoService extratoService;

    @Autowired
    MembroService membroService;

    @Autowired
    PagamentoService pagamentoService;

    @Autowired
    DespesaService despesaService;

    @Autowired
    ConfiguracaoService configuracaoService;

    @Test
    void calcular_extrato_mes_sem_movimentos() {
        configuracaoService.setValorMensalidade(new BigDecimal("50.00"));
        var extrato = extratoService.calcularExtrato(YearMonth.of(2025, 2));
        assertThat(extrato.saldoAnterior()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(extrato.entradas()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(extrato.saidas()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(extrato.saldoFinal()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(extrato.movimentos()).isEmpty();
    }

    @Test
    void calcular_extrato_com_pagamento_e_despesa() {
        configuracaoService.setValorMensalidade(new BigDecimal("50.00"));
        var membro = membroService.criar("João", null);
        pagamentoService.registrar(membro.getId(), LocalDate.of(2025, 2, 5), FormaPagamento.PIX, YearMonth.of(2025, 2));
        despesaService.criar("Despesa teste", LocalDate.of(2025, 2, 10), new BigDecimal("30.00"));

        var extrato = extratoService.calcularExtrato(YearMonth.of(2025, 2));
        assertThat(extrato.entradas()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(extrato.saidas()).isEqualByComparingTo(new BigDecimal("30.00"));
        assertThat(extrato.saldoFinal()).isEqualByComparingTo(new BigDecimal("20.00"));
        assertThat(extrato.movimentos()).hasSize(2);
    }
}

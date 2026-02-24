package xyz.archbuild.despesa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class DespesaServiceTest {

    @Autowired
    DespesaService despesaService;

    @Test
    void criar_e_listar_despesa() {
        var despesa = despesaService.criar("Material de limpeza", LocalDate.of(2025, 2, 10), new BigDecimal("150.00"));
        assertThat(despesa.getId()).isNotNull();
        assertThat(despesa.getDescricao()).isEqualTo("Material de limpeza");
        assertThat(despesa.getValor()).isEqualByComparingTo(new BigDecimal("150.00"));

        var lista = despesaService.listar(PageRequest.ofSize(10));
        assertThat(lista).hasSize(1);
    }

    @Test
    void criar_despesa_valor_negativo_lanca_excecao() {
        assertThatThrownBy(() -> despesaService.criar("Teste", LocalDate.now(), new BigDecimal("-10")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positivo");
    }
}

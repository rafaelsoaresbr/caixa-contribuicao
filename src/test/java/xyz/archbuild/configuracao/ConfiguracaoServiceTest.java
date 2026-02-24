package xyz.archbuild.configuracao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class ConfiguracaoServiceTest {

    @Autowired
    ConfiguracaoService configuracaoService;

    @Autowired
    ConfiguracaoRepository configuracaoRepository;

    @Test
    void getValorMensalidade_retornaPadraoQuandoNaoConfigurado() {
        configuracaoRepository.deleteAll();
        var valor = configuracaoService.getValorMensalidade();
        assertThat(valor).isEqualByComparingTo(new BigDecimal("50.00"));
    }

    @Test
    void setValorMensalidade_e_getValorMensalidade() {
        configuracaoService.setValorMensalidade(new BigDecimal("75.50"));
        var valor = configuracaoService.getValorMensalidade();
        assertThat(valor).isEqualByComparingTo(new BigDecimal("75.50"));
    }

    @Test
    void setValorMensalidade_valorNegativo_lancaExcecao() {
        assertThatThrownBy(() -> configuracaoService.setValorMensalidade(new BigDecimal("-10")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positivo");
    }
}

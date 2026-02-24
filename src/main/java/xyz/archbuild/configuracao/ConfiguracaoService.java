package xyz.archbuild.configuracao;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ConfiguracaoService {

    private static final BigDecimal VALOR_MENSALIDADE_PADRAO = new BigDecimal("50.00");

    private final ConfiguracaoRepository configuracaoRepository;

    ConfiguracaoService(ConfiguracaoRepository configuracaoRepository) {
        this.configuracaoRepository = configuracaoRepository;
    }

    @Transactional(readOnly = true)
    public BigDecimal getValorMensalidade() {
        return configuracaoRepository.findById(Configuracao.CHAVE_VALOR_MENSALIDADE)
                .map(c -> new BigDecimal(c.getValor()))
                .orElse(VALOR_MENSALIDADE_PADRAO);
    }

    @Transactional
    public void setValorMensalidade(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor da mensalidade deve ser positivo");
        }
        var config = configuracaoRepository.findById(Configuracao.CHAVE_VALOR_MENSALIDADE)
                .orElseGet(() -> new Configuracao(Configuracao.CHAVE_VALOR_MENSALIDADE, valor.toString()));
        config.setValor(valor.toString());
        configuracaoRepository.saveAndFlush(config);
    }

    @Transactional
    public void inicializarValorMensalidadeSeNecessario() {
        if (!configuracaoRepository.existsById(Configuracao.CHAVE_VALOR_MENSALIDADE)) {
            configuracaoRepository.save(new Configuracao(Configuracao.CHAVE_VALOR_MENSALIDADE, VALOR_MENSALIDADE_PADRAO.toString()));
        }
    }
}

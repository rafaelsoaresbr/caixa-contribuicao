package xyz.archbuild.configuracao;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ConfiguracaoInicializador implements CommandLineRunner {

    private final ConfiguracaoService configuracaoService;

    ConfiguracaoInicializador(ConfiguracaoService configuracaoService) {
        this.configuracaoService = configuracaoService;
    }

    @Override
    public void run(String... args) {
        configuracaoService.inicializarValorMensalidadeSeNecessario();
    }
}

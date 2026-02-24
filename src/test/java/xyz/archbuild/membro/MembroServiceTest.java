package xyz.archbuild.membro;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class MembroServiceTest {

    @Autowired
    MembroService membroService;

    @Test
    void criar_e_listar_membro() {
        var membro = membroService.criar("João Silva", LocalDate.of(1990, 5, 15));
        assertThat(membro.getId()).isNotNull();
        assertThat(membro.getNome()).isEqualTo("João Silva");
        assertThat(membro.getDataNascimento()).isEqualTo(LocalDate.of(1990, 5, 15));

        var lista = membroService.listar(PageRequest.ofSize(10));
        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).getNome()).isEqualTo("João Silva");
    }

    @Test
    void atualizar_membro() {
        var membro = membroService.criar("Maria", null);
        membroService.atualizar(membro.getId(), "Maria Santos", LocalDate.of(1985, 3, 20));

        var atualizado = membroService.buscarPorId(membro.getId()).orElseThrow();
        assertThat(atualizado.getNome()).isEqualTo("Maria Santos");
        assertThat(atualizado.getDataNascimento()).isEqualTo(LocalDate.of(1985, 3, 20));
    }

    @Test
    void excluir_membro() {
        var membro = membroService.criar("Pedro", null);
        membroService.excluir(membro.getId());
        assertThat(membroService.buscarPorId(membro.getId())).isEmpty();
    }

    @Test
    void criar_membro_nome_vazio_lanca_excecao() {
        assertThatThrownBy(() -> membroService.criar("", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("obrigatório");
    }
}

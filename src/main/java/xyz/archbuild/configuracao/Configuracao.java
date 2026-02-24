package xyz.archbuild.configuracao;

import jakarta.persistence.*;

@Entity
@Table(name = "configuracao")
public class Configuracao {

    public static final String CHAVE_VALOR_MENSALIDADE = "mensalidade.valor";

    @Id
    @Column(name = "chave", nullable = false, length = 100)
    private String chave;

    @Column(name = "valor", nullable = false, length = 50)
    private String valor;

    protected Configuracao() {
    }

    public Configuracao(String chave, String valor) {
        this.chave = chave;
        this.valor = valor;
    }

    public String getChave() {
        return chave;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }
}

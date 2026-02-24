package xyz.archbuild.despesa;

import jakarta.persistence.*;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "despesa")
public class Despesa {

    public static final int DESCRICAO_MAX_LENGTH = 300;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "despesa_id")
    private Long id;

    @Column(name = "descricao", nullable = false, length = DESCRICAO_MAX_LENGTH)
    private String descricao = "";

    @Column(name = "data", nullable = false)
    private LocalDate data;

    @Column(name = "valor", nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;

    protected Despesa() {
    }

    public Despesa(String descricao, LocalDate data, BigDecimal valor) {
        setDescricao(descricao);
        this.data = data;
        setValor(valor);
    }

    public @Nullable Long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição é obrigatória");
        }
        if (descricao.length() > DESCRICAO_MAX_LENGTH) {
            throw new IllegalArgumentException("Descrição excede " + DESCRICAO_MAX_LENGTH + " caracteres");
        }
        this.descricao = descricao.trim();
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor deve ser positivo");
        }
        this.valor = valor;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || !getClass().isAssignableFrom(obj.getClass())) {
            return false;
        }
        if (obj == this) {
            return true;
        }
        Despesa other = (Despesa) obj;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

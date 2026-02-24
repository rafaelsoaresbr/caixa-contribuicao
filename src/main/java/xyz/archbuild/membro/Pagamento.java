package xyz.archbuild.membro;

import jakarta.persistence.*;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.time.YearMonth;

@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "pagamento_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membro_id", nullable = false)
    private Membro membro;

    @Column(name = "data_pagamento", nullable = false)
    private LocalDate dataPagamento;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false, length = 20)
    private FormaPagamento formaPagamento;

    @Column(name = "mes_referencia", nullable = false, length = 7)
    @Convert(converter = YearMonthConverter.class)
    private YearMonth mesReferencia;

    protected Pagamento() {
    }

    public Pagamento(Membro membro, LocalDate dataPagamento, FormaPagamento formaPagamento, YearMonth mesReferencia) {
        this.membro = membro;
        this.dataPagamento = dataPagamento;
        this.formaPagamento = formaPagamento;
        this.mesReferencia = mesReferencia;
    }

    public @Nullable Long getId() {
        return id;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public YearMonth getMesReferencia() {
        return mesReferencia;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || !getClass().isAssignableFrom(obj.getClass())) {
            return false;
        }
        if (obj == this) {
            return true;
        }
        Pagamento other = (Pagamento) obj;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

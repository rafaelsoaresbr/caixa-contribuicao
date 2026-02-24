package xyz.archbuild.membro;

import jakarta.persistence.*;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "membro")
public class Membro {

    public static final int NOME_MAX_LENGTH = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "membro_id")
    private Long id;

    @Column(name = "nome", nullable = false, length = NOME_MAX_LENGTH)
    private String nome = "";

    @Column(name = "data_nascimento")
    @Nullable
    private LocalDate dataNascimento;

    @OneToMany(mappedBy = "membro", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pagamento> pagamentos = new ArrayList<>();

    protected Membro() {
    }

    public Membro(String nome, LocalDate dataNascimento) {
        setNome(nome);
        this.dataNascimento = dataNascimento;
    }

    public @Nullable Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        if (nome.length() > NOME_MAX_LENGTH) {
            throw new IllegalArgumentException("Nome excede " + NOME_MAX_LENGTH + " caracteres");
        }
        this.nome = nome.trim();
    }

    public @Nullable LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(@Nullable LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || !getClass().isAssignableFrom(obj.getClass())) {
            return false;
        }
        if (obj == this) {
            return true;
        }
        Membro other = (Membro) obj;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

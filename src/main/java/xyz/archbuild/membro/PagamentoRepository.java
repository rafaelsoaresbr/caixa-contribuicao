package xyz.archbuild.membro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    Optional<Pagamento> findByMembroIdAndMesReferencia(Long membroId, YearMonth mesReferencia);

    @Query("SELECT p FROM Pagamento p WHERE p.membro.id = :membroId AND p.mesReferencia IN :meses")
    List<Pagamento> findByMembroIdAndMesReferenciaIn(Long membroId, Set<YearMonth> meses);

    @Query("SELECT p FROM Pagamento p WHERE p.membro.id IN :membroIds AND p.mesReferencia IN :meses")
    List<Pagamento> findByMembroIdInAndMesReferenciaIn(Set<Long> membroIds, Set<YearMonth> meses);

    List<Pagamento> findByDataPagamentoBetween(LocalDate inicio, LocalDate fim);

    List<Pagamento> findByDataPagamentoBefore(LocalDate date);
}

package xyz.archbuild.despesa;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    Slice<Despesa> findAllByOrderByDataDesc(Pageable pageable);

    List<Despesa> findByDataBetweenOrderByDataAsc(LocalDate inicio, LocalDate fim);

    List<Despesa> findByDataBefore(LocalDate date);
}

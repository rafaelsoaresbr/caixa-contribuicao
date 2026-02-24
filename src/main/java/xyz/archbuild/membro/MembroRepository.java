package xyz.archbuild.membro;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembroRepository extends JpaRepository<Membro, Long> {

    Slice<Membro> findAllByOrderByNomeAsc(Pageable pageable);
}

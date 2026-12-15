package br.uepb.lab.repository;

import br.uepb.lab.model.Descarte;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DescarteRepository extends JpaRepository<Descarte, Long> {
    Optional<Descarte> findByAmostraId(Long amostraId);
}

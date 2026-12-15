package br.uepb.lab.repository;

import br.uepb.lab.model.Setor;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SetorRepository extends JpaRepository<Setor, Long> {
    Optional<Setor> findByNomeSetor(String nomeSetor);
}

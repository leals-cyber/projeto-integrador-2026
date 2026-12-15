package br.uepb.lab.repository;

import br.uepb.lab.model.Amostra;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AmostraRepository extends JpaRepository<Amostra, Long> {
    Optional<Amostra> findByCodigoIdentificador(String codigoIdentificador);

    List<Amostra> findByPacienteCpfOrderByDataColetaDesc(String cpf);

    Optional<Amostra> findTopByCodigoIdentificadorStartingWithOrderByCodigoIdentificadorDesc(String prefixo);
}

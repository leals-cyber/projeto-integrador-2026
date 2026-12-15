package br.uepb.lab.repository;

import br.uepb.lab.model.Movimentacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {
    List<Movimentacao> findByAmostraIdOrderByDataHoraAscIdAsc(Long amostraId);
}

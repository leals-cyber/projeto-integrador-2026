package br.uepb.lab.model;

import br.uepb.lab.exception.RegraNegocioException;
import jakarta.persistence.*;

@Entity
@Table(name = "setor")
public class Setor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_setor", nullable = false, length = 80, unique = true)
    private String nomeSetor;

    @Column(length = 200)
    private String descricao;

    @Column(nullable = false)
    private boolean ativo = true;

    /** UML: isAtivo() */
    public boolean isAtivo() {
        return ativo;
    }

    /** UML: alocarAmostra() — UC04 (fluxo alternativo 2a: setor de destino inativo). */
    public void alocarAmostra(Amostra amostra) {
        if (!isAtivo()) {
            throw new RegraNegocioException("Setor de destino inativo");
        }
        amostra.setSetorAtual(this);
    }

    public Long getId() { return id; }
    public String getNomeSetor() { return nomeSetor; }
    public void setNomeSetor(String nomeSetor) { this.nomeSetor = nomeSetor; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}

package br.uepb.lab.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacao")
public class Movimentacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "amostra_id", nullable = false)
    private Amostra amostra;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "setor_id", nullable = false)
    private Setor setor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior")
    private StatusAmostra statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_novo", nullable = false)
    private StatusAmostra statusNovo;

    @Column(length = 500)
    private String observacao;

    /**
     * UML: registrarMovimento() — RN04: toda movimentação guarda autoria (usuário)
     * e data/hora exata.
     */
    public static Movimentacao registrarMovimento(Amostra amostra, Setor setor, StatusAmostra anterior,
            StatusAmostra novo, Usuario usuario, String observacao) {
        Movimentacao m = new Movimentacao();
        m.amostra = amostra;
        m.setor = setor;
        m.statusAnterior = anterior;
        m.statusNovo = novo;
        m.usuario = usuario;
        m.dataHora = LocalDateTime.now();
        m.observacao = observacao;
        return m;
    }

    public Long getId() { return id; }
    public Amostra getAmostra() { return amostra; }
    public Setor getSetor() { return setor; }
    public Usuario getUsuario() { return usuario; }
    public LocalDateTime getDataHora() { return dataHora; }
    public StatusAmostra getStatusAnterior() { return statusAnterior; }
    public StatusAmostra getStatusNovo() { return statusNovo; }
    public String getObservacao() { return observacao; }
}

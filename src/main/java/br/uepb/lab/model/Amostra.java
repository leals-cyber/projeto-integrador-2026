package br.uepb.lab.model;

import br.uepb.lab.exception.RegraNegocioException;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "amostra")
public class Amostra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** RN01: identificador único gerado no cadastro. */
    @Column(name = "codigo_identificador", nullable = false, length = 30, unique = true)
    private String codigoIdentificador;

    @Column(name = "tipo_material", nullable = false, length = 80)
    private String tipoMaterial;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_atual", nullable = false)
    private StatusAmostra statusAtual = StatusAmostra.COLETADA;

    @Column(name = "data_coleta", nullable = false)
    private LocalDateTime dataColeta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "setor_atual_id", nullable = false)
    private Setor setorAtual;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cadastrado_por_id", nullable = false)
    private Usuario cadastradoPor;

    @PrePersist
    void prePersist() {
        if (dataColeta == null) {
            dataColeta = LocalDateTime.now();
        }
    }

    /** UML: estaDescartada() — RN03. */
    public boolean estaDescartada() {
        return statusAtual == StatusAmostra.DESCARTADA;
    }

    /** UML: atualizarStatus() — RN02 (ordem lógica) e RN03 (bloqueio após descarte). */
    public void atualizarStatus(StatusAmostra novoStatus) {
        if (estaDescartada()) {
            throw new RegraNegocioException("RN03: amostra descartada não pode ser alterada.");
        }
        if (!statusAtual.podeTransitarPara(novoStatus)) {
            throw new RegraNegocioException(
                    "RN02: transição inválida de " + statusAtual + " para " + novoStatus + ".");
        }
        this.statusAtual = novoStatus;
    }

    public Long getId() { return id; }
    public String getCodigoIdentificador() { return codigoIdentificador; }
    public void setCodigoIdentificador(String codigoIdentificador) { this.codigoIdentificador = codigoIdentificador; }
    public String getTipoMaterial() { return tipoMaterial; }
    public void setTipoMaterial(String tipoMaterial) { this.tipoMaterial = tipoMaterial; }
    public StatusAmostra getStatusAtual() { return statusAtual; }
    public LocalDateTime getDataColeta() { return dataColeta; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }
    public Setor getSetorAtual() { return setorAtual; }
    public void setSetorAtual(Setor setorAtual) { this.setorAtual = setorAtual; }
    public Usuario getCadastradoPor() { return cadastradoPor; }
    public void setCadastradoPor(Usuario cadastradoPor) { this.cadastradoPor = cadastradoPor; }
}

package br.uepb.lab.model;

import br.uepb.lab.exception.RegraNegocioException;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "descarte")
public class Descarte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "amostra_id", nullable = false, unique = true)
    private Amostra amostra;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 300)
    private String motivo;

    @Column(name = "data_descarte", nullable = false)
    private LocalDateTime dataDescarte;

    /** UML: registrarMotivo() — UC05 fluxo alternativo 2a (motivo obrigatório). */
    public static Descarte registrarMotivo(Amostra amostra, String motivo, Usuario usuario) {
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException("Motivo do descarte é obrigatório");
        }
        if (motivo.length() > 300) {
            throw new RegraNegocioException("Motivo do descarte deve ter no máximo 300 caracteres.");
        }
        Descarte d = new Descarte();
        d.amostra = amostra;
        d.motivo = motivo.trim();
        d.usuario = usuario;
        d.dataDescarte = LocalDateTime.now();
        return d;
    }

    public Long getId() { return id; }
    public Amostra getAmostra() { return amostra; }
    public Usuario getUsuario() { return usuario; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getDataDescarte() { return dataDescarte; }
}

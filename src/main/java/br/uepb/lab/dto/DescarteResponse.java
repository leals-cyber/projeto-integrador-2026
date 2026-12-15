package br.uepb.lab.dto;

import br.uepb.lab.model.Descarte;
import java.time.LocalDateTime;

public record DescarteResponse(String motivo, String usuario, LocalDateTime dataDescarte) {

    public static DescarteResponse de(Descarte d) {
        return new DescarteResponse(d.getMotivo(), d.getUsuario().getNome(), d.getDataDescarte());
    }
}

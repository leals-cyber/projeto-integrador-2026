package br.uepb.lab.dto;

import br.uepb.lab.model.Amostra;
import br.uepb.lab.model.StatusAmostra;
import java.time.LocalDateTime;

public record AmostraResponse(
        Long id,
        String codigoIdentificador,
        String tipoMaterial,
        StatusAmostra statusAtual,
        Long pacienteId,
        String pacienteNome,
        String setorAtual,
        String cadastradoPor,
        LocalDateTime dataColeta) {

    public static AmostraResponse de(Amostra a) {
        return new AmostraResponse(a.getId(), a.getCodigoIdentificador(), a.getTipoMaterial(), a.getStatusAtual(),
                a.getPaciente().getId(), a.getPaciente().getNome(), a.getSetorAtual().getNomeSetor(),
                a.getCadastradoPor().getNome(), a.getDataColeta());
    }
}

package br.uepb.lab.dto;

import java.time.LocalDate;

/** UC01: informe pacienteId (paciente existente) OU nome (+ cpf e dataNascimento) para novo paciente. */
public record CadastroAmostraRequest(
        Long pacienteId,
        String nome,
        String cpf,
        LocalDate dataNascimento,
        String tipoMaterial) {
}

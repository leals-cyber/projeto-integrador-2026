package br.uepb.lab.controller;

import br.uepb.lab.dto.*;
import br.uepb.lab.service.AmostraService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/amostras")
public class AmostraController {

    private static final String LOGIN = "X-Usuario-Matricula";

    private final AmostraService service;

    public AmostraController(AmostraService service) {
        this.service = service;
    }

    /** UC01 - Cadastrar Amostra */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AmostraResponse cadastrar(@RequestHeader(LOGIN) String matricula, @RequestBody CadastroAmostraRequest req) {
        return service.cadastrar(matricula, req);
    }

    /** UC02 - Atualizar Status (e localização) da Amostra */
    @PatchMapping("/{id}/status")
    public AmostraResponse atualizarStatus(@RequestHeader(LOGIN) String matricula, @PathVariable Long id,
            @RequestBody AtualizarStatusRequest req) {
        return service.atualizarStatus(matricula, id, req);
    }

    /** UC04 - Registrar Tramitação Setorial */
    @PostMapping("/{id}/tramitacao")
    public AmostraResponse tramitar(@RequestHeader(LOGIN) String matricula, @PathVariable Long id,
            @RequestBody TramitacaoRequest req) {
        return service.tramitar(matricula, id, req);
    }

    /** UC05 - Registrar Descarte de Amostra */
    @PostMapping("/{id}/descarte")
    public RastreabilidadeResponse descartar(@RequestHeader(LOGIN) String matricula, @PathVariable Long id,
            @RequestBody DescarteRequest req) {
        return service.descartar(matricula, id, req);
    }

    /** UC03 - Consultar por código identificador */
    @GetMapping("/codigo/{codigo}")
    public AmostraResponse porCodigo(@RequestHeader(LOGIN) String matricula, @PathVariable String codigo) {
        return service.consultarPorCodigo(matricula, codigo);
    }

    /** UC03 - Consultar por CPF do paciente */
    @GetMapping
    public List<AmostraResponse> porCpf(@RequestHeader(LOGIN) String matricula, @RequestParam String cpf) {
        return service.consultarPorCpf(matricula, cpf);
    }

    /** UC03 - Histórico completo (rastreabilidade) */
    @GetMapping("/{id}/rastreabilidade")
    public RastreabilidadeResponse rastreabilidade(@RequestHeader(LOGIN) String matricula, @PathVariable Long id) {
        return service.rastrear(matricula, id);
    }
}

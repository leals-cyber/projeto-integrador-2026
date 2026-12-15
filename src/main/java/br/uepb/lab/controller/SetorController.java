package br.uepb.lab.controller;

import br.uepb.lab.repository.SetorRepository;
import br.uepb.lab.service.AutenticacaoService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

/** Lista os setores (ids usados em UC02 e UC04). */
@RestController
@RequestMapping("/api/setores")
public class SetorController {

    private final SetorRepository setorRepository;
    private final AutenticacaoService autenticacao;

    public SetorController(SetorRepository setorRepository, AutenticacaoService autenticacao) {
        this.setorRepository = setorRepository;
        this.autenticacao = autenticacao;
    }

    @GetMapping
    public List<Map<String, Object>> listar(@RequestHeader("X-Usuario-Matricula") String matricula) {
        autenticacao.autenticar(matricula);
        return setorRepository.findAll().stream()
                .map(s -> Map.<String, Object>of("id", s.getId(), "nomeSetor", s.getNomeSetor(),
                        "ativo", s.isAtivo()))
                .toList();
    }
}

package br.uepb.lab.service;

import static br.uepb.lab.model.PerfilUsuario.FARMACEUTICO_BIOMEDICO;
import static br.uepb.lab.model.PerfilUsuario.RECEPCIONISTA;
import static br.uepb.lab.model.PerfilUsuario.TECNICO;

import br.uepb.lab.dto.*;
import br.uepb.lab.exception.RecursoNaoEncontradoException;
import br.uepb.lab.exception.RegraNegocioException;
import br.uepb.lab.model.*;
import br.uepb.lab.repository.*;
import java.time.Year;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Casos de uso do sistema:
 * UC01 cadastrar, UC02 atualizarStatus, UC03 consultar/rastrear,
 * UC04 tramitar, UC05 descartar.
 */
@Service
@Transactional
public class AmostraService {

    public static final String SETOR_INICIAL = "Recepção";

    private final AmostraRepository amostraRepository;
    private final PacienteRepository pacienteRepository;
    private final SetorRepository setorRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final DescarteRepository descarteRepository;
    private final AutenticacaoService autenticacao;

    public AmostraService(AmostraRepository amostraRepository, PacienteRepository pacienteRepository,
            SetorRepository setorRepository, MovimentacaoRepository movimentacaoRepository,
            DescarteRepository descarteRepository, AutenticacaoService autenticacao) {
        this.amostraRepository = amostraRepository;
        this.pacienteRepository = pacienteRepository;
        this.setorRepository = setorRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.descarteRepository = descarteRepository;
        this.autenticacao = autenticacao;
    }

    // ------------------------------------------------------------------ UC01
    public AmostraResponse cadastrar(String matricula, CadastroAmostraRequest req) {
        Usuario usuario = autenticacao.exigir(matricula, RECEPCIONISTA);

        if (req.tipoMaterial() == null || req.tipoMaterial().isBlank()) {
            throw new RegraNegocioException("RN01: o tipo de material da amostra é obrigatório.");
        }
        Paciente paciente = resolverPaciente(req);
        Setor recepcao = setorRepository.findByNomeSetor(SETOR_INICIAL)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setor inicial '" + SETOR_INICIAL + "' não cadastrado."));

        Amostra amostra = new Amostra();
        amostra.setCodigoIdentificador(gerarCodigo());   // RN01
        amostra.setTipoMaterial(req.tipoMaterial().trim());
        amostra.setPaciente(paciente);
        amostra.setSetorAtual(recepcao);
        amostra.setCadastradoPor(usuario);
        amostraRepository.save(amostra);                 // status inicial: COLETADA

        movimentacaoRepository.save(Movimentacao.registrarMovimento(
                amostra, recepcao, null, amostra.getStatusAtual(), usuario, "Cadastro inicial da amostra"));
        return AmostraResponse.de(amostra);
    }

    private Paciente resolverPaciente(CadastroAmostraRequest req) {
        if (req.pacienteId() != null) {
            return pacienteRepository.findById(req.pacienteId())
                    .orElseThrow(() -> new RegraNegocioException("Paciente informado não encontrado."));
        }
        if (req.nome() == null || req.nome().isBlank()) {
            throw new RegraNegocioException("Dados obrigatórios do paciente ausentes: informe pacienteId ou nome.");
        }
        String cpf = req.cpf() == null || req.cpf().isBlank() ? null : req.cpf().replaceAll("\\D", "");
        if (cpf != null) {
            if (cpf.length() != 11) {
                throw new RegraNegocioException("CPF inválido: deve conter 11 dígitos.");
            }
            var existente = pacienteRepository.findByCpf(cpf);
            if (existente.isPresent()) {
                return existente.get();
            }
        }
        Paciente p = new Paciente();
        p.setNome(req.nome().trim());
        p.setCpf(cpf);
        p.setDataNascimento(req.dataNascimento());
        return pacienteRepository.save(p);
    }

    /** RN01: código único no formato LAB-AAAA-NNNN. */
    private String gerarCodigo() {
        String prefixo = "LAB-" + Year.now().getValue() + "-";
        int proximo = amostraRepository
                .findTopByCodigoIdentificadorStartingWithOrderByCodigoIdentificadorDesc(prefixo)
                .map(a -> Integer.parseInt(a.getCodigoIdentificador().substring(prefixo.length())) + 1)
                .orElse(1);
        return prefixo + String.format("%04d", proximo);
    }

    // ------------------------------------------------------------------ UC02
    public AmostraResponse atualizarStatus(String matricula, Long amostraId, AtualizarStatusRequest req) {
        Usuario usuario = autenticacao.exigir(matricula, TECNICO, FARMACEUTICO_BIOMEDICO);
        if (req.novoStatus() == null) {
            throw new RegraNegocioException("O novo status é obrigatório.");
        }
        if (req.novoStatus() == StatusAmostra.DESCARTADA) {
            throw new RegraNegocioException("Para descartar uma amostra use o registro de descarte (UC05), que exige motivo.");
        }
        Amostra amostra = buscarPorId(amostraId);
        StatusAmostra anterior = amostra.getStatusAtual();

        amostra.atualizarStatus(req.novoStatus());       // RN02 / RN03
        if (req.setorDestinoId() != null && !req.setorDestinoId().equals(amostra.getSetorAtual().getId())) {
            buscarSetor(req.setorDestinoId()).alocarAmostra(amostra);
        }
        movimentacaoRepository.save(Movimentacao.registrarMovimento(
                amostra, amostra.getSetorAtual(), anterior, amostra.getStatusAtual(), usuario, req.observacao()));
        return AmostraResponse.de(amostra);
    }

    // ------------------------------------------------------------------ UC04
    public AmostraResponse tramitar(String matricula, Long amostraId, TramitacaoRequest req) {
        Usuario usuario = autenticacao.exigir(matricula, TECNICO);
        Amostra amostra = buscarPorId(amostraId);
        if (amostra.estaDescartada()) {
            throw new RegraNegocioException("RN03: amostras descartadas não recebem movimentação.");
        }
        if (req.setorDestinoId() == null) {
            throw new RegraNegocioException("O setor de destino é obrigatório.");
        }
        Setor destino = buscarSetor(req.setorDestinoId());
        if (amostra.getSetorAtual().getId().equals(destino.getId())) {
            throw new RegraNegocioException("A amostra já está no setor de destino informado.");
        }
        destino.alocarAmostra(amostra);                  // valida isAtivo()
        movimentacaoRepository.save(Movimentacao.registrarMovimento(
                amostra, destino, amostra.getStatusAtual(), amostra.getStatusAtual(), usuario, req.observacao()));
        return AmostraResponse.de(amostra);
    }

    // ------------------------------------------------------------------ UC05
    public RastreabilidadeResponse descartar(String matricula, Long amostraId, DescarteRequest req) {
        Usuario usuario = autenticacao.exigir(matricula, TECNICO, FARMACEUTICO_BIOMEDICO);
        Amostra amostra = buscarPorId(amostraId);

        // Valida o motivo antes de qualquer alteração (fluxo alternativo 2a)
        Descarte descarte = Descarte.registrarMotivo(amostra, req.motivo(), usuario);

        StatusAmostra anterior = amostra.getStatusAtual();
        amostra.atualizarStatus(StatusAmostra.DESCARTADA);   // RN02 / RN03
        descarteRepository.save(descarte);
        movimentacaoRepository.save(Movimentacao.registrarMovimento(
                amostra, amostra.getSetorAtual(), anterior, StatusAmostra.DESCARTADA, usuario,
                "Descartada: " + descarte.getMotivo()));
        return rastrear(amostraId);
    }

    // ------------------------------------------------------------------ UC03
    @Transactional(readOnly = true)
    public AmostraResponse consultarPorCodigo(String matricula, String codigo) {
        autenticacao.autenticar(matricula);
        Amostra a = amostraRepository.findByCodigoIdentificador(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Não há registros correspondentes ao código informado."));
        return AmostraResponse.de(a);
    }

    @Transactional(readOnly = true)
    public List<AmostraResponse> consultarPorCpf(String matricula, String cpf) {
        autenticacao.autenticar(matricula);
        String limpo = cpf == null ? "" : cpf.replaceAll("\\D", "");
        List<AmostraResponse> lista = amostraRepository.findByPacienteCpfOrderByDataColetaDesc(limpo)
                .stream().map(AmostraResponse::de).toList();
        if (lista.isEmpty()) {
            throw new RecursoNaoEncontradoException("Não há registros correspondentes ao CPF informado.");
        }
        return lista;
    }

    @Transactional(readOnly = true)
    public RastreabilidadeResponse rastrear(String matricula, Long amostraId) {
        autenticacao.autenticar(matricula);
        return rastrear(amostraId);
    }

    private RastreabilidadeResponse rastrear(Long amostraId) {
        Amostra amostra = buscarPorId(amostraId);
        List<MovimentacaoResponse> historico = movimentacaoRepository
                .findByAmostraIdOrderByDataHoraAscIdAsc(amostraId)
                .stream().map(MovimentacaoResponse::de).toList();
        DescarteResponse descarte = descarteRepository.findByAmostraId(amostraId)
                .map(DescarteResponse::de).orElse(null);
        return new RastreabilidadeResponse(AmostraResponse.de(amostra), historico, descarte);
    }

    // ------------------------------------------------------------------ apoio
    /** UML: buscarPorId() */
    private Amostra buscarPorId(Long id) {
        return amostraRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Amostra não encontrada."));
    }

    private Setor buscarSetor(Long id) {
        return setorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado."));
    }
}

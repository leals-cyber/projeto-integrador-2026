package br.uepb.lab.service;

import br.uepb.lab.exception.AcessoNegadoException;
import br.uepb.lab.model.PerfilUsuario;
import br.uepb.lab.model.Usuario;
import br.uepb.lab.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

/**
 * Pré-condição "usuário autenticado" dos casos de uso.
 * Simplificação acadêmica: o usuário é identificado pelo header X-Usuario-Matricula
 * (sem senha/token). Em produção, trocar por Spring Security + JWT.
 */
@Service
public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository;

    public AutenticacaoService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /** UML: autenticar() */
    public Usuario autenticar(String matricula) {
        if (matricula == null || matricula.isBlank()) {
            throw new AcessoNegadoException("Usuário não autenticado.");
        }
        return usuarioRepository.findByMatricula(matricula.trim())
                .orElseThrow(() -> new AcessoNegadoException("Usuário não autenticado: matrícula inexistente."));
    }

    /** Autentica e verifica a permissão do perfil (UML: temPermissao()). */
    public Usuario exigir(String matricula, PerfilUsuario... perfisPermitidos) {
        Usuario u = autenticar(matricula);
        if (!u.temPermissao(perfisPermitidos)) {
            throw new AcessoNegadoException("Perfil " + u.getPerfil() + " sem permissão para esta operação.");
        }
        return u;
    }
}

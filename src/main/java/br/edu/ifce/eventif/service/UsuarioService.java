package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.CadastroForm;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario cadastrar(CadastroForm form) {
        String email = form.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new RegraNegocioException("Já existe uma conta com este email.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(form.getNome());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(form.getSenha()));
        usuario.getPerfis().add(buscarPerfil(Perfil.PARTICIPANTE));
        return usuarioRepository.save(usuario);
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public void concederOrganizador(Long usuarioId) {
        Usuario usuario = buscarPorId(usuarioId);
        if (usuario.temPerfil(Perfil.ORGANIZADOR)) {
            throw new RegraNegocioException("O usuário já é organizador.");
        }
        usuario.getPerfis().add(buscarPerfil(Perfil.ORGANIZADOR));
    }

    @Transactional
    public void retirarOrganizador(Long usuarioId) {
        Usuario usuario = buscarPorId(usuarioId);
        if (!usuario.temPerfil(Perfil.ORGANIZADOR)) {
            throw new RegraNegocioException("O usuário não é organizador.");
        }
        usuario.getPerfis().removeIf(perfil -> perfil.getNome().equals(Perfil.ORGANIZADOR));
    }

    private Perfil buscarPerfil(String nome) {
        return perfilRepository.findByNome(nome)
                .orElseThrow(() -> new IllegalStateException("Perfil não cadastrado: " + nome));
    }
}

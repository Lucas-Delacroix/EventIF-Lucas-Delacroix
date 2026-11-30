package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataLoader implements CommandLineRunner {

    private static final String SENHA_PADRAO = "123456";

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(PerfilRepository perfilRepository,
                      UsuarioRepository usuarioRepository,
                      PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (perfilRepository.count() > 0) {
            return;
        }

        Perfil participante = perfilRepository.save(new Perfil(Perfil.PARTICIPANTE));
        Perfil organizador = perfilRepository.save(new Perfil(Perfil.ORGANIZADOR));
        Perfil admin = perfilRepository.save(new Perfil(Perfil.ADMIN));

        criarUsuario("Administrador", "admin@eventif.com", admin);
    }

    private Usuario criarUsuario(String nome, String email, Perfil... perfis) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(SENHA_PADRAO));
        for (Perfil perfil : perfis) {
            usuario.getPerfis().add(perfil);
        }
        return usuarioRepository.save(usuario);
    }
}

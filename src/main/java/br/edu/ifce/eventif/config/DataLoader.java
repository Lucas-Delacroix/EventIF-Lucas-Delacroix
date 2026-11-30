package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.TipoAtividade;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {

    private static final String SENHA_PADRAO = "123456";

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;
    private final InscricaoRepository inscricaoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(PerfilRepository perfilRepository,
                      UsuarioRepository usuarioRepository,
                      CategoriaRepository categoriaRepository,
                      EventoRepository eventoRepository,
                      InscricaoRepository inscricaoRepository,
                      PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
        this.inscricaoRepository = inscricaoRepository;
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
        Usuario ana = criarUsuario("Ana Organizadora", "organizador@eventif.com", organizador);
        criarUsuario("Bruno Organizador", "organizador2@eventif.com", organizador);
        Usuario carlos = criarUsuario("Carlos Participante", "participante@eventif.com", participante);

        Categoria semana = categoriaRepository.save(new Categoria("Semana de Curso"));
        Categoria congresso = categoriaRepository.save(new Categoria("Congresso"));

        LocalDate inicioFuturo = LocalDate.now().plusDays(7);
        Evento semanaComputacao = criarEvento("Semana da Computação",
                "Palestras, minicursos e oficinas sobre tecnologia.", "Auditório do IFCE",
                inicioFuturo, inicioFuturo.plusDays(2), StatusEvento.PUBLICADO, semana, ana);
        criarAtividade(semanaComputacao, "Abertura: carreira em TI", TipoAtividade.PALESTRA, "Profa. Maria",
                inicioFuturo.atTime(9, 0), 2, 100);
        criarAtividade(semanaComputacao, "Minicurso de Spring Boot", TipoAtividade.MINICURSO, "Prof. João",
                inicioFuturo.plusDays(1).atTime(14, 0), 4, 20);
        criarAtividade(semanaComputacao, "Oficina de Git", TipoAtividade.OFICINA, "Prof. Pedro",
                inicioFuturo.plusDays(2).atTime(9, 0), 3, 1);
        eventoRepository.save(semanaComputacao);

        LocalDate inicioPassado = LocalDate.now().minusDays(30);
        Evento congressoPesquisa = criarEvento("Congresso de Pesquisa e Inovação",
                "Apresentação de trabalhos científicos.", "Campus Fortaleza",
                inicioPassado, inicioPassado.plusDays(1), StatusEvento.ENCERRADO, congresso, ana);
        Atividade palestra = criarAtividade(congressoPesquisa, "Ciência aberta", TipoAtividade.PALESTRA,
                "Dr. Lucas", inicioPassado.atTime(10, 0), 2, 50);
        Atividade oficina = criarAtividade(congressoPesquisa, "Escrita científica", TipoAtividade.OFICINA,
                "Dra. Paula", inicioPassado.plusDays(1).atTime(14, 0), 4, 30);
        eventoRepository.save(congressoPesquisa);

        criarInscricao(carlos, palestra, true);
        criarInscricao(carlos, oficina, true);
    }

    private Usuario criarUsuario(String nome, String email, Perfil perfil) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(SENHA_PADRAO));
        usuario.getPerfis().add(perfil);
        return usuarioRepository.save(usuario);
    }

    private Evento criarEvento(String titulo, String descricao, String local, LocalDate dataInicio,
                               LocalDate dataFim, StatusEvento status, Categoria categoria, Usuario organizador) {
        Evento evento = new Evento();
        evento.setTitulo(titulo);
        evento.setDescricao(descricao);
        evento.setLocal(local);
        evento.setDataInicio(dataInicio);
        evento.setDataFim(dataFim);
        evento.setStatus(status);
        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);
        return evento;
    }

    private Atividade criarAtividade(Evento evento, String titulo, TipoAtividade tipo, String ministrante,
                                     LocalDateTime inicio, int cargaHoraria, int vagas) {
        Atividade atividade = new Atividade();
        atividade.setTitulo(titulo);
        atividade.setTipo(tipo);
        atividade.setMinistrante(ministrante);
        atividade.setInicio(inicio);
        atividade.setFim(inicio.plusHours(cargaHoraria));
        atividade.setCargaHoraria(cargaHoraria);
        atividade.setVagas(vagas);
        atividade.setEvento(evento);
        evento.getAtividades().add(atividade);
        return atividade;
    }

    private void criarInscricao(Usuario usuario, Atividade atividade, boolean presente) {
        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(usuario);
        inscricao.setAtividade(atividade);
        inscricao.setDataHora(atividade.getInicio().minusDays(5));
        inscricao.setPresente(presente);
        inscricaoRepository.save(inscricao);
    }
}

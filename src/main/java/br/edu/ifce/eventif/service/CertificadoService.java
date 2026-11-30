package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.Certificado;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class CertificadoService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final InscricaoRepository inscricaoRepository;
    private final EventoService eventoService;
    private final UsuarioService usuarioService;

    public CertificadoService(InscricaoRepository inscricaoRepository,
                              EventoService eventoService,
                              UsuarioService usuarioService) {
        this.inscricaoRepository = inscricaoRepository;
        this.eventoService = eventoService;
        this.usuarioService = usuarioService;
    }

    public Certificado montar(Long eventoId, String emailParticipante) {
        Usuario usuario = usuarioService.buscarPorEmail(emailParticipante);
        Evento evento = eventoService.buscarPorId(eventoId);

        if (evento.getStatus() != StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("O certificado só fica disponível depois que o evento é encerrado.");
        }
        List<Inscricao> presencas = inscricaoRepository.findByUsuarioAndAtividadeEventoAndPresenteTrue(usuario, evento);
        if (presencas.isEmpty()) {
            throw new RegraNegocioException("Você não tem presença registrada em nenhuma atividade deste evento.");
        }

        List<Atividade> atividades = new ArrayList<>();
        int cargaHorariaTotal = 0;
        for (Inscricao inscricao : presencas) {
            atividades.add(inscricao.getAtividade());
            cargaHorariaTotal += inscricao.getAtividade().getCargaHoraria();
        }
        return new Certificado(usuario.getNome(), evento, atividades, cargaHorariaTotal);
    }

    public byte[] gerarPdf(Long eventoId, String emailParticipante) {
        Certificado certificado = montar(eventoId, emailParticipante);
        Evento evento = certificado.evento();

        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4.rotate(), 60, 60, 60, 60);
        PdfWriter.getInstance(documento, saida);
        documento.open();

        Font fonteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 32);
        Font fonteTexto = FontFactory.getFont(FontFactory.HELVETICA, 14);
        Font fonteNegrito = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);

        Paragraph titulo = new Paragraph("CERTIFICADO", fonteTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(30);
        documento.add(titulo);

        String texto = "Certificamos que " + certificado.nomeParticipante()
                + " participou do evento " + evento.getTitulo()
                + ", realizado em " + evento.getLocal()
                + " de " + evento.getDataInicio().format(FORMATO_DATA)
                + " a " + evento.getDataFim().format(FORMATO_DATA)
                + ", com carga horária total de " + certificado.cargaHorariaTotal() + " horas.";
        Paragraph corpo = new Paragraph(texto, fonteTexto);
        corpo.setAlignment(Element.ALIGN_JUSTIFIED);
        corpo.setSpacingAfter(20);
        documento.add(corpo);

        documento.add(new Paragraph("Atividades com presença:", fonteNegrito));
        for (Atividade atividade : certificado.atividades()) {
            documento.add(new Paragraph("- " + atividade.getTitulo() + " (" + atividade.getTipo() + ") - "
                    + atividade.getCargaHoraria() + "h", fonteTexto));
        }

        documento.close();
        return saida.toByteArray();
    }
}

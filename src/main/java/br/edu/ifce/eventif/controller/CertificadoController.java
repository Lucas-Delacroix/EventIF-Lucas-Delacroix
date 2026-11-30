package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.service.CertificadoService;
import br.edu.ifce.eventif.service.RegraNegocioException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/certificados/{eventoId}")
public class CertificadoController {

    private final CertificadoService certificadoService;

    public CertificadoController(CertificadoService certificadoService) {
        this.certificadoService = certificadoService;
    }

    @GetMapping
    public String certificado(@PathVariable Long eventoId, Principal principal,
                              Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("certificado", certificadoService.montar(eventoId, principal.getName()));
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/inscricoes";
        }
        return "certificados/certificado";
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long eventoId, Principal principal) {
        byte[] pdf;
        try {
            pdf = certificadoService.gerarPdf(eventoId, principal.getName());
        } catch (RegraNegocioException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=certificado.pdf")
                .body(pdf);
    }
}

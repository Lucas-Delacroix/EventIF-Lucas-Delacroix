package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.service.AtividadeService;
import br.edu.ifce.eventif.service.InscricaoService;
import br.edu.ifce.eventif.service.RegraNegocioException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/inscricoes")
public class InscricaoController {

    private final InscricaoService inscricaoService;
    private final AtividadeService atividadeService;

    public InscricaoController(InscricaoService inscricaoService, AtividadeService atividadeService) {
        this.inscricaoService = inscricaoService;
        this.atividadeService = atividadeService;
    }

    @GetMapping
    public String minhasInscricoes(Principal principal, Model model) {
        model.addAttribute("inscricoes", inscricaoService.listarDoParticipante(principal.getName()));
        return "inscricoes/lista";
    }

    @PostMapping("/atividade/{atividadeId}")
    public String inscrever(@PathVariable Long atividadeId, Principal principal, RedirectAttributes redirect) {
        Long eventoId = atividadeService.buscarPorId(atividadeId).getEvento().getId();
        try {
            Inscricao inscricao = inscricaoService.inscrever(atividadeId, principal.getName());
            if (inscricao.isListaEspera()) {
                redirect.addFlashAttribute("sucesso", "Vagas esgotadas: você entrou na lista de espera.");
            } else {
                redirect.addFlashAttribute("sucesso", "Inscrição realizada com sucesso.");
            }
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/eventos/" + eventoId;
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            inscricaoService.cancelar(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Inscrição cancelada.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/inscricoes";
    }
}

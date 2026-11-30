package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.service.AtividadeService;
import br.edu.ifce.eventif.service.InscricaoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/organizador/atividades/{atividadeId}/inscritos")
public class OrganizadorPresencaController {

    private final InscricaoService inscricaoService;
    private final AtividadeService atividadeService;

    public OrganizadorPresencaController(InscricaoService inscricaoService, AtividadeService atividadeService) {
        this.inscricaoService = inscricaoService;
        this.atividadeService = atividadeService;
    }

    @GetMapping
    public String inscritos(@PathVariable Long atividadeId, Principal principal, Model model) {
        model.addAttribute("atividade", atividadeService.buscarDoOrganizador(atividadeId, principal.getName()));
        model.addAttribute("inscricoes", inscricaoService.listarInscritos(atividadeId, principal.getName()));
        return "organizador/inscritos";
    }

    @PostMapping
    public String registrarPresenca(@PathVariable Long atividadeId,
                                    @RequestParam(defaultValue = "") List<Long> presentes,
                                    Principal principal, RedirectAttributes redirect) {
        inscricaoService.registrarPresenca(atividadeId, presentes, principal.getName());
        redirect.addFlashAttribute("sucesso", "Presença registrada.");
        return "redirect:/organizador/atividades/" + atividadeId + "/inscritos";
    }
}

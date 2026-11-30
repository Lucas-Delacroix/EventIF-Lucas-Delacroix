package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.TipoAtividade;
import br.edu.ifce.eventif.service.AtividadeService;
import br.edu.ifce.eventif.service.EventoService;
import br.edu.ifce.eventif.service.RegraNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/organizador/eventos/{eventoId}/atividades")
public class OrganizadorAtividadeController {

    private final AtividadeService atividadeService;
    private final EventoService eventoService;

    public OrganizadorAtividadeController(AtividadeService atividadeService, EventoService eventoService) {
        this.atividadeService = atividadeService;
        this.eventoService = eventoService;
    }

    @GetMapping
    public String listar(@PathVariable Long eventoId, Principal principal, Model model) {
        model.addAttribute("evento", eventoService.buscarDoOrganizador(eventoId, principal.getName()));
        return "organizador/atividades";
    }

    @GetMapping("/nova")
    public String nova(@PathVariable Long eventoId, Principal principal, Model model) {
        model.addAttribute("evento", eventoService.buscarDoOrganizador(eventoId, principal.getName()));
        model.addAttribute("atividade", new Atividade());
        model.addAttribute("tipos", TipoAtividade.values());
        return "organizador/atividade-form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long eventoId, @PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("evento", eventoService.buscarDoOrganizador(eventoId, principal.getName()));
        model.addAttribute("atividade", atividadeService.buscarDoOrganizador(id, principal.getName()));
        model.addAttribute("tipos", TipoAtividade.values());
        return "organizador/atividade-form";
    }

    @PostMapping
    public String salvar(@PathVariable Long eventoId, @Valid @ModelAttribute Atividade atividade,
                         BindingResult result, Principal principal, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("evento", eventoService.buscarDoOrganizador(eventoId, principal.getName()));
            model.addAttribute("tipos", TipoAtividade.values());
            return "organizador/atividade-form";
        }
        try {
            atividadeService.salvar(eventoId, atividade, principal.getName());
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("evento", eventoService.buscarDoOrganizador(eventoId, principal.getName()));
            model.addAttribute("tipos", TipoAtividade.values());
            return "organizador/atividade-form";
        }
        redirect.addFlashAttribute("sucesso", "Atividade salva com sucesso.");
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long eventoId, @PathVariable Long id, Principal principal,
                          RedirectAttributes redirect) {
        atividadeService.excluir(id, principal.getName());
        redirect.addFlashAttribute("sucesso", "Atividade excluída.");
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }
}

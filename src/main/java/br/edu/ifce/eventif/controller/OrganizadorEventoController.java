package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.CategoriaService;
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
@RequestMapping("/organizador/eventos")
public class OrganizadorEventoController {

    private final EventoService eventoService;
    private final CategoriaService categoriaService;

    public OrganizadorEventoController(EventoService eventoService, CategoriaService categoriaService) {
        this.eventoService = eventoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String meusEventos(Principal principal, Model model) {
        model.addAttribute("eventos", eventoService.listarDoOrganizador(principal.getName()));
        return "organizador/eventos";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        Evento evento = new Evento();
        evento.setCategoria(new Categoria());
        model.addAttribute("evento", evento);
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "organizador/evento-form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("evento", eventoService.buscarDoOrganizador(id, principal.getName()));
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "organizador/evento-form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute Evento evento, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "organizador/evento-form";
        }
        try {
            eventoService.salvar(evento, principal.getName());
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "organizador/evento-form";
        }
        redirect.addFlashAttribute("sucesso", "Evento salvo com sucesso.");
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        eventoService.excluir(id, principal.getName());
        redirect.addFlashAttribute("sucesso", "Evento excluído.");
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/{id}/publicar")
    public String publicar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            eventoService.publicar(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Evento publicado.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/{id}/encerrar")
    public String encerrar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            eventoService.encerrar(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Evento encerrado.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/organizador/eventos";
    }
}

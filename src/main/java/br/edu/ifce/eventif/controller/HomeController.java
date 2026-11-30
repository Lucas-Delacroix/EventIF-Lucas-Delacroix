package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.EventoService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final EventoService eventoService;
    private final CategoriaService categoriaService;

    public HomeController(EventoService eventoService, CategoriaService categoriaService) {
        this.eventoService = eventoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(required = false) Long categoriaId,
                         @RequestParam(defaultValue = "0") int pagina,
                         Model model) {
        Page<Evento> eventos = eventoService.listarPublicados(categoriaId, pagina);
        model.addAttribute("eventos", eventos);
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("categoriaId", categoriaId);
        return "index";
    }

    @GetMapping("/eventos/{id}")
    public String detalhes(@PathVariable Long id, Model model) {
        model.addAttribute("evento", eventoService.buscarVisivelAoPublico(id));
        return "eventos/detalhes";
    }
}

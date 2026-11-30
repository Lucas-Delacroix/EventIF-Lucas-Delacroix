package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.RegraNegocioException;
import br.edu.ifce.eventif.service.UsuarioService;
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

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public AdminController(CategoriaService categoriaService, UsuarioService usuarioService) {
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/categorias")
    public String categorias(Model model) {
        model.addAttribute("categoria", new Categoria());
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "admin/categorias";
    }

    @GetMapping("/categorias/{id}/editar")
    public String editarCategoria(@PathVariable Long id, Model model) {
        model.addAttribute("categoria", categoriaService.buscarPorId(id));
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "admin/categorias";
    }

    @PostMapping("/categorias")
    public String salvarCategoria(@Valid @ModelAttribute Categoria categoria, BindingResult result,
                                  Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "admin/categorias";
        }
        categoriaService.salvar(categoria);
        redirect.addFlashAttribute("sucesso", "Categoria salva com sucesso.");
        return "redirect:/admin/categorias";
    }

    @PostMapping("/categorias/{id}/excluir")
    public String excluirCategoria(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            categoriaService.excluir(id);
            redirect.addFlashAttribute("sucesso", "Categoria excluída.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/categorias";
    }

    @GetMapping("/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/conceder-organizador")
    public String concederOrganizador(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            usuarioService.concederOrganizador(id);
            redirect.addFlashAttribute("sucesso", "Perfil de organizador concedido.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/retirar-organizador")
    public String retirarOrganizador(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            usuarioService.retirarOrganizador(id);
            redirect.addFlashAttribute("sucesso", "Perfil de organizador retirado.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}

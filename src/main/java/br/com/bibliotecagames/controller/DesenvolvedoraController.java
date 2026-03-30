package br.com.bibliotecagames.controller;

import br.com.bibliotecagames.model.Desenvolvedora;
import br.com.bibliotecagames.model.Games;
import br.com.bibliotecagames.repository.DesenvolvedoraRepository;
import br.com.bibliotecagames.service.DesenvolvedoraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@Controller
@RequestMapping("/dev")
public class DesenvolvedoraController {

    @Autowired
    private DesenvolvedoraRepository desenvolvedoraRepository;

    // Exibir formulário
    @GetMapping("/novo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("desenvolvedora", new Desenvolvedora());
        model.addAttribute("desenvolvedoras", desenvolvedoraRepository.findAll());
        return "desenvolvedora/cadastro-desenvolvedora"; // Nome do template Thymeleaf
    }

       // Processar submissão do formulário
    @PostMapping("/salvar")
    public String salvarDesenvolvedora(
            @Valid Desenvolvedora desenvolvedora,
            BindingResult result) {

        desenvolvedoraRepository.save(desenvolvedora);



        if (result.hasErrors()) {
            return "desenvolvedora/cadastro-desenvolvedora";
        }

        // Redirecionar para lista ou página de sucesso
        return "redirect:/dev";
    }

    // Página para listar desenvolvedoras
    @GetMapping
    public String listarDesenvolvedoras(Model model) {
        List<Desenvolvedora> ListaDesenvolvedoras = desenvolvedoraRepository.findAll();
        model.addAttribute("desenvolvedoras", ListaDesenvolvedoras);
        return "desenvolvedora/lista-desenvolvedoras";
    }

    @GetMapping("/excluir/{id}")
    public String excluirDesenvolvedora(Model model, @PathVariable Long id) {
        desenvolvedoraRepository.deleteById(id);
        return "redirect:/dev";
    }

    @GetMapping("/editar/{id}")
    public String editarDesenvolvedora(@PathVariable("id") Long id, Model model) {
        model.addAttribute("desenvolvedoras", desenvolvedoraRepository.findById(id));

        return "desenvolvedora/editar-desenvolvedora";
    }
}

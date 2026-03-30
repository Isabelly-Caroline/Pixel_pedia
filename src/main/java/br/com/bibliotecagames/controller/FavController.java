package br.com.bibliotecagames.controller;

import br.com.bibliotecagames.model.FavGames;
import br.com.bibliotecagames.model.Games;
import br.com.bibliotecagames.model.Usuario;
import br.com.bibliotecagames.repository.FavRepository;
import br.com.bibliotecagames.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/fav")
public class FavController {

    @Autowired
    private FavRepository favRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String listagem(Model model, Principal principal) {

        Usuario usuario = userRepository.findByUsernameOptional(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        List<FavGames> lista = favRepository.findByUsuarioId(usuario.getId());

        model.addAttribute("favGames", lista);

        return "games/lista-favoritos";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable("id") Long id) {

        // Busca o aluno no banco de dados
        FavGames favGames = favRepository.findById(id).orElseThrow(()
                -> new IllegalArgumentException("ID inválido"));

        // Exclui o aluno do banco de dados
        favRepository.delete(favGames);

        // Redireciona para a página de listagem de alunos
        return "redirect:/fav";
    }

}

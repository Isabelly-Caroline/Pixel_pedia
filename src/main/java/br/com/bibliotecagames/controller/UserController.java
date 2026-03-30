package br.com.bibliotecagames.controller;

import br.com.bibliotecagames.model.Usuario;
import br.com.bibliotecagames.repository.RoleRepository;
import br.com.bibliotecagames.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private RoleRepository roleRepository;

    @GetMapping("/novo")
    public String cadastro(Model model) {
        model.addAttribute("user", new Usuario());
        return "User/form-inserir";
    }

    @GetMapping("/cadastrar")
    public String cadastrar(Model model) {
        model.addAttribute("user", new Usuario());
        return "admin/cadastrar-usuario";
    }

    @GetMapping
    public String listagem(Model model) {
        List<Usuario> ListaUser = userRepository.findAll();
        model.addAttribute("users", ListaUser);
        return "User/listagem-user";
    }

    @PostMapping("/salvar")
    public String salvarUser(@Valid Usuario user,
                             BindingResult result,
                             RedirectAttributes attributes) {

        if (result.hasErrors()) {
            return "redirect:/user/novo";
        }

        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        user.addRole(roleRepository);

        userRepository.save(user);

        attributes.addFlashAttribute("mensagem", "Usuário salvo com sucesso!");
        return "redirect:/login";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable("id") Long id) {
        userRepository.deleteById(id);
        return "redirect:/user";
    }

    @GetMapping("/alterar/{id}")
    public String formAlterar(@PathVariable("id") Long id, Model model) {
        model.addAttribute("user", userRepository.findById(id).get());
        return "User/form-alterar";
    }
}

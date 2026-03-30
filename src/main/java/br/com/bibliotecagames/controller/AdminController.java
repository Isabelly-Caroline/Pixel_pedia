package br.com.bibliotecagames.controller;

import br.com.bibliotecagames.model.Admin;
import br.com.bibliotecagames.model.Role;
import br.com.bibliotecagames.repository.AdminRepository;
import br.com.bibliotecagames.repository.FavRepository;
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

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private FavRepository favRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @GetMapping
    public String listagem(Model model) {
        model.addAttribute("admins", adminRepository.findAll());
        return "admin/listagem-admin";
    }

    @GetMapping("/novo")
    public String cadastro(Model model) {
        model.addAttribute("admin", new Admin());
        return "admin/form-inserir-adm";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid Admin admin, BindingResult result,
                         RedirectAttributes attributes) throws IOException {

        if (result.hasErrors()) {
            return "admin/form-inserir-adm";
        }

        if (admin.getSenha() != null && !admin.getSenha().isEmpty()) {

            admin.getUsuario().setUsername(admin.getNome());
            admin.getUsuario().setEmail(admin.getEmail());
            admin.getUsuario().setCpf(admin.getCpf());
            admin.getUsuario().setPassword(
                    bCryptPasswordEncoder.encode(admin.getSenha())
            );

            // 🔥 CORREÇÃO DEFINITIVA
            admin.getUsuario().getRoles().clear();
            Role roleAdmin = roleRepository.findByName("ROLE_ADMIN");
            admin.getUsuario().getRoles().add(roleAdmin);
        }

        adminRepository.save(admin);

        attributes.addFlashAttribute("mensagem", "Administrador salvo com sucesso!");
        return "redirect:/admin";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes attributes) {

        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido"));

        if (admin.getUsuario() != null) {
            admin.getUsuario().getRoles().clear();
            userRepository.save(admin.getUsuario());
        }

        adminRepository.delete(admin);

        attributes.addFlashAttribute("mensagem", "Administrador excluído!");
        return "redirect:/admin";
    }

    @GetMapping("/alterar/{id}")
    public String formAlterar(@PathVariable("id") Long id, Model model) {
        model.addAttribute("admin", adminRepository.findById(id).get());

        return "admin/form-alterar-adm";
    }
}

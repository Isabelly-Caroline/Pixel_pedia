package br.com.bibliotecagames.controller;

import br.com.bibliotecagames.model.Desenvolvedora;
import br.com.bibliotecagames.model.FavGames;
import br.com.bibliotecagames.model.Games;
import br.com.bibliotecagames.model.Usuario;
import br.com.bibliotecagames.repository.DesenvolvedoraRepository;
import br.com.bibliotecagames.repository.FavRepository;
import br.com.bibliotecagames.repository.GamesRepository;
import br.com.bibliotecagames.repository.UserRepository;
import br.com.bibliotecagames.service.DesenvolvedoraService;
import jakarta.persistence.PostRemove;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Optional;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/games")
public class GamesController {

    @Autowired
    private DesenvolvedoraRepository desenvolvedoraRepository;

    @Autowired
    private GamesRepository gamesRepository;

    @Autowired
    private FavRepository favRepository;

    @Autowired
    private UserRepository userRepository;


    @GetMapping("/novo")
    public String cadastrar(Model model) {
        // Busca todas as desenvolvedoras no banco
        List<Desenvolvedora> desenvolvedoras = desenvolvedoraRepository.findAll();
        model.addAttribute("desenvolvedoras", desenvolvedoras);
        // Inicializa o objeto que será preenchido no formulário
        model.addAttribute("game", new Games());

        // Retorna a view Thymeleaf do formulário
        return "games/cadastro-games";
    }




    @GetMapping
    public String listagem(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "plataforma", required = false) String plataforma,
            Model model) {

        List<Games> ListaGames;

        if (plataforma != null && !plataforma.isEmpty()) {
            // Se o usuário clicou em uma plataforma
            ListaGames = gamesRepository.findByPlataformaIgnoreCase(plataforma);
            model.addAttribute("plataformaSelecionada", plataforma);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            // Se o usuário buscou por nome
            ListaGames = gamesRepository.findByNomeContainingIgnoreCase(keyword);
        } else {
            // Se não houver filtro, traz tudo
            ListaGames = gamesRepository.findAll();
        }

        model.addAttribute("games", ListaGames);
        model.addAttribute("keyword", keyword);
        return "games/listagem-games";
    }

    @GetMapping("/admin")
    public String listagemADM(Model model) {
        List<Games> ListaGames = gamesRepository.findAll();
        model.addAttribute("games", ListaGames);
        return "games/listagem-games-adm";
    }



    @PostMapping("/salvar")
    public String salvar(
            @RequestParam("imagem") MultipartFile imagem,
            @Valid @ModelAttribute("game") Games game,
            BindingResult result,
            Model model,
            RedirectAttributes attributes
    ) throws IOException {

        // sempre envia a lista de desenvolvedoras de volta para o form
        List<Desenvolvedora> desenvolvedoras = desenvolvedoraRepository.findAll();
        model.addAttribute("desenvolvedoras", desenvolvedoras);

        // Se houver erros de validação
        if (result.hasErrors()) {

            // Se está EDITANDO → volta para a página editar-game
            if (game.getId() != null) {
                return "games/editar-game";
            }

            // Se está cadastrando → volta para cadastro
            return "games/cadastro-games";
        }

        Games antigo = null;

        // Se está editando, buscar o game antigo
        if (game.getId() != null) {
            antigo = gamesRepository.findById(game.getId()).orElse(null);
        }

        // Manter imagem antiga se nenhuma nova for enviada
        if (antigo != null && imagem.isEmpty()) {
            game.setImagemUrl(antigo.getImagemUrl());
        }

        // salvar para gerar ID
        gamesRepository.save(game);

        // Se enviou nova imagem
        if (!imagem.isEmpty()) {

            String extensao = imagem.getOriginalFilename()
                    .substring(imagem.getOriginalFilename().lastIndexOf('.'));

            String nomeArquivo = "jogo-" + game.getId() + extensao;

            Path caminho = Paths.get("src/main/resources/static/assets/img/games/" + nomeArquivo);
            Files.write(caminho, imagem.getBytes());

            game.setImagemUrl("/assets/img/games/" + nomeArquivo);
            gamesRepository.save(game);
        }

        attributes.addFlashAttribute("mensagem", "Jogo salvo com sucesso!");

        return "redirect:/games/admin";
    }




    @GetMapping("/favoritar/{id}")
    public String favoritar(@PathVariable Long id, Principal principal) {

        Usuario usuario = getUsuarioLogado(principal);

        // evitar duplicação
        if (favRepository.existsByUsuarioIdAndGameId(usuario.getId(), id)) {
            return "redirect:/fav";
        }

        Games game = gamesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Game não encontrado"));

        FavGames fav = new FavGames();
        fav.setGameId(game.getId());
        fav.setCategoriaId(game.getCategoriaId());
        fav.setImagemUrl(game.getImagemUrl());
        fav.setGenero(game.getGenero());
        fav.setNome(game.getNome());
        fav.setPlataforma(game.getPlataforma());
        fav.setDescricao(game.getDescricao());
        fav.setLink(game.getLink());

        fav.setUsuario(usuario); // RELACIONA FAVORITO → USUÁRIO

        favRepository.save(fav);

        return "redirect:/fav";
    }


    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes attributes) {
        Optional<Games> gameOptional = gamesRepository.findById(id);
        Optional<FavGames> favOptional = favRepository.findById(id);

        if (gameOptional.isPresent() && favOptional.isPresent()) {
            Games games = gameOptional.get();
            FavGames favGames = favOptional.get();
            favRepository.delete(favGames);
            gamesRepository.delete(games);
            attributes.addFlashAttribute("mensagemSucesso", "Jogo excluído com sucesso!");
        } else if(gameOptional.isPresent()) {
            Games games = gameOptional.get();
            gamesRepository.delete(games);
        }else {
            attributes.addFlashAttribute("mensagemErro", "Jogo não encontrado.");
        }


        return "redirect:/games/admin";
    }


    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {

        Games game = gamesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Jogo não encontrado"));

        List<Desenvolvedora> desenvolvedoras = desenvolvedoraRepository.findAll();

        model.addAttribute("game", game);
        model.addAttribute("desenvolvedoras", desenvolvedoras);

        return "games/editar-game";
    }


    private Usuario getUsuarioLogado(Principal principal) {
        return userRepository.findByUsernameOptional(principal.getName())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

}

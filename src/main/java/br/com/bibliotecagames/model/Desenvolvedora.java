package br.com.bibliotecagames.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Entity
public class Desenvolvedora {

    // Getters e Setters
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty(message = "O nome da desenvolvedora é obrigatório.")
    private String nome;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "desenvolvedora_id")
    private List<Games> games;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "desenvolvedora_id")
    private List<FavGames> favGames;

}

package br.com.bibliotecagames.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import br.com.bibliotecagames.model.Desenvolvedora;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;



@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Games {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String descricao;
    private String genero;
    private String imagemUrl;
    private String plataforma;
    private Long categoriaId;
    private String link;

    @ManyToOne
    @JoinColumn(name = "desenvolvedora_id") // Chave estrangeira no banco
    private Desenvolvedora desenvolvedora;



}

package br.com.bibliotecagames.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum PerfilAcesso {

    admin("Admin"),
    publico("Publico"),
    restrito("Restrito");
    private String descricao;

}

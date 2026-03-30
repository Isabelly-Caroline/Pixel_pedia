package br.com.bibliotecagames.model;

import br.com.bibliotecagames.repository.RoleRepository;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.br.CPF;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String password;

    @CPF(message = "CPF inválido!")
    private String cpf;

    private String email;
    private String senha;

    // Admin possui um Usuario
    // CascadeType.ALL -> salva/deleta o usuario junto
    // orphanRemoval = true -> garante exclusão automática do usuário quando Admin é deletado
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "usuario_id", referencedColumnName = "id")
    private Usuario usuario = new Usuario();

    // Constante para role
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    // Ao cadastrar Admin, já adiciona a role ADMIN no Usuario vinculado
    public void addRole(RoleRepository roleRepository) {
        Role role = roleRepository.findByName(ROLE_ADMIN);
        this.usuario.getRoles().add(role);
    }

}

package br.com.estoque.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.estoque.model.Usuario; // Importa a classe Usuario

@Repository // Marca como a camada de acesso ao banco (faz o papel do antigo DAO)
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // O JpaRepository já traz pronto: save, findAll, findById, deleteById, count...

    // O Spring monta o SELECT sozinho pelo nome do método (WHERE login = ?)
    // Usado no login e para descobrir o usuário logado
    Optional<Usuario> findByLogin(String login);

    // Retorna true se já existe alguém com esse login (impede duplicidade no RF02)
    boolean existsByLogin(String login);
}

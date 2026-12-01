package com.subtours.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import com.subtours.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    @EntityGraph(attributePaths = "perfis")
    Optional<Usuario> findByLogin(String login);

    @Override
    @EntityGraph(attributePaths = "perfis")
    Optional<Usuario> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "perfis")
    List<Usuario> findAll();
}

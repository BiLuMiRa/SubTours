package com.subtours.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.subtours.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLogin(String login);
}
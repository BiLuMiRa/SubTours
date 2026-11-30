package com.subtours.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.subtours.enums.perfilEnum;
import com.subtours.model.Usuario;
import com.subtours.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UsuariosIniciais implements CommandLineRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (repository.count() > 0) return;
        salvar("admin", "Admin@123", perfilEnum.ADMINISTRADOR);
        salvar("pesquisador", "Pesq@123", perfilEnum.PESQUISADOR);
        salvar("consulta", "Cons@123", perfilEnum.CONSULTA);
    }

    private void salvar(String login, String senha, perfilEnum perfil) {
        Usuario u = new Usuario();
        u.setLogin(login);
        u.setSenha(passwordEncoder.encode(senha)); // nunca em texto puro (slide 32)
        u.getPerfis().add(perfil);
        repository.save(u);
    }
}

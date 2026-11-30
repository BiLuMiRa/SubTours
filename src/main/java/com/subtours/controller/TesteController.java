package com.subtours.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.subtours.exception.ConflitoException;
import com.subtours.exception.RecursoNaoEncontradoException;

@RestController
@RequestMapping("/teste")
public class TesteController {
    @GetMapping("/404") public void a() { throw new RecursoNaoEncontradoException("Caverna"); }
    @GetMapping("/409") public void b() { throw new ConflitoException("conflito de teste"); }
    @GetMapping("/500") public void c() { throw new IllegalStateException("segredo interno"); }
}
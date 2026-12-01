package com.subtours.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.subtours.model.Expedicao;
import com.subtours.repository.ExpedicaoRepository;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController 
@RequestMapping("/api/expedicoes")
public class ExpedicaoController {

    private final ExpedicaoRepository repository;

    public ExpedicaoController(ExpedicaoRepository er){
        this.repository = er;
    }

    @GetMapping("")
    public ResponseEntity<List<Expedicao>> listarTodos(){
        List<Expedicao> result = repository.findAll();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Optional<Expedicao>> buscarExpedicao(@PathVariable("id") Long id){
        Optional<Expedicao> result = repository.findById(id);
        if(result.isPresent()){
            return ResponseEntity.ok(result);
        }
        
        return ResponseEntity.notFound().build();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Expedicao> criarExpedicao(@RequestBody Expedicao dados){
        if(dados.getIdExped() != null){
            return ResponseEntity.badRequest().build();
        }

        Expedicao expedicaoSalva = repository.save(dados);

        URI loc = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(expedicaoSalva.getIdExped()).toUri();

        return ResponseEntity.created(loc).body(expedicaoSalva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Expedicao> atualizarExpedicao(@RequestBody Expedicao dados, @PathVariable("id") Long id){
        if(dados.getIdExped() != null && !dados.getIdExped().equals(id)){
            return ResponseEntity.badRequest().build();
        }

        Expedicao expedicaoAtualizada = repository.save(dados);

        if(expedicaoAtualizada == null){
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(expedicaoAtualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarExpedicao(@PathVariable("id") Long id){
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
package com.focusfit.alunoexercicio.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.focusfit.alunoexercicio.service.AlunoExercicioService;
import com.focusfit.alunoexercico.model.AlunoExercicio;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/alunoexercicios")
@CrossOrigin(origins = "*")
public class AlunoExercicioController {
    
    @Autowired
    private AlunoExercicioService exercicioService;
    
    // GET: Listar todos os exercícios
    @GetMapping("/listarTodos")
    public ResponseEntity<List<AlunoExercicio>> listarTodos() {
        List<AlunoExercicio> exercicios = exercicioService.listarTodos();
        return ResponseEntity.ok(exercicios);
    }
    
    // GET: Buscar exercício específico
    @GetMapping("/{academia}/{username}/{exercicio}")
    public ResponseEntity<AlunoExercicio> buscarExercicio(
            @PathVariable String academia,
            @PathVariable String username,
            @PathVariable String exercicio) {
        
        Optional<AlunoExercicio> exercicioEncontrado = exercicioService.buscarPorId(academia, username, exercicio);
        return exercicioEncontrado.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    // GET: Listar todos exercícios do aluno
    @GetMapping("/aluno/{academia}/{username}")
    public ResponseEntity<List<AlunoExercicio>> listarPorAluno(
            @PathVariable String academia,
            @PathVariable String username) {
        
        List<AlunoExercicio> exercicios = exercicioService.buscarPorAluno(academia, username);
        return ResponseEntity.ok(exercicios);
    }
    
    // POST: Criar exercício
    @PostMapping
    public ResponseEntity<AlunoExercicio> criarExercicio(@Valid @RequestBody AlunoExercicio exercicio) {
        AlunoExercicio novoExercicio = exercicioService.salvar(exercicio);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoExercicio);
    }
    
    // PUT: Atualizar exercício
    @PutMapping("/{academia}/{username}/{exercicio}")
    public ResponseEntity<AlunoExercicio> atualizarExercicio(
            @PathVariable String academia,
            @PathVariable String username,
            @PathVariable String exercicio,
            @Valid @RequestBody AlunoExercicio exercicioAtualizado) {
        
        try {
            // Verificar se existe
            Optional<AlunoExercicio> existente = exercicioService.buscarPorId(academia, username, exercicio);
            if (existente.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            // Manter a chave primária
            exercicioAtualizado.setAcademia(academia);
            exercicioAtualizado.setUsername(username);
            exercicioAtualizado.setExercicio(exercicio);
            
            AlunoExercicio atualizado = exercicioService.salvar(exercicioAtualizado);
            return ResponseEntity.ok(atualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // DELETE: Deletar exercício
    @DeleteMapping("/{academia}/{username}/{exercicio}")
    public ResponseEntity<Void> deletarExercicio(
            @PathVariable String academia,
            @PathVariable String username,
            @PathVariable String exercicio) {
        
        exercicioService.deletar(academia, username, exercicio);
        return ResponseEntity.noContent().build();
    }
}
package com.focusfit.aluno.controller;



import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.focusfit.aluno.model.Aluno;
import com.focusfit.aluno.service.AlunoService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/alunos")
@CrossOrigin(origins = "*")
public class AlunoController {
    
    @Autowired
    private AlunoService alunoService;
    
    // GET: Listar todos os alunos
    @GetMapping("/listarTodos")
    public ResponseEntity<List<Aluno>> listarTodos() {
        List<Aluno> alunos = alunoService.listarTodos();
        return ResponseEntity.ok(alunos);
    }
    
    // GET: Buscar aluno por academia e username
    @GetMapping("/{academia}/{username}")
    public ResponseEntity<Aluno> buscarAluno(
            @PathVariable String academia,
            @PathVariable String username) {
        
        Optional<Aluno> aluno = alunoService.buscarPorId(academia, username);
        return aluno.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    // GET: Listar por academia
    @GetMapping("/academia/{academia}")
    public ResponseEntity<List<Aluno>> listarPorAcademia(@PathVariable String academia) {
        List<Aluno> alunos = alunoService.listarPorAcademia(academia);
        return ResponseEntity.ok(alunos);
    }
    
    // GET: Listar por professor
    @GetMapping("/professor/{professor}")
    public ResponseEntity<List<Aluno>> listarPorProfessor(@PathVariable String professor) {
        List<Aluno> alunos = alunoService.listarPorProfessor(professor);
        return ResponseEntity.ok(alunos);
    }
    
    // GET: Buscar por nome
    @GetMapping("/buscar/{nome}")
    public ResponseEntity<List<Aluno>> buscarPorNome(@PathVariable String nome) {
        List<Aluno> alunos = alunoService.buscarPorNome(nome);
        return ResponseEntity.ok(alunos);
    }
    
    // GET: Listar ativos
    @GetMapping("/ativos")
    public ResponseEntity<List<Aluno>> listarAtivos() {
        List<Aluno> alunos = alunoService.listarAtivos();
        return ResponseEntity.ok(alunos);
    }
    
    // POST: Criar aluno
    @PostMapping
    public ResponseEntity<Aluno> criarAluno(@Valid @RequestBody Aluno aluno) {
        Aluno novoAluno = alunoService.criarAluno(aluno);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoAluno);
    }
    
    // PUT: Atualizar aluno
    @PutMapping("/{academia}/{username}")
    public ResponseEntity<Aluno> atualizarAluno(
            @PathVariable String academia,
            @PathVariable String username,
            @Valid @RequestBody Aluno aluno) {
        
        try {
            Aluno alunoAtualizado = alunoService.atualizarAluno(academia, username, aluno);
            return ResponseEntity.ok(alunoAtualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // PATCH: Alterar status
    @PatchMapping("/{academia}/{username}/status/{status}")
    public ResponseEntity<Void> alterarStatus(
            @PathVariable String academia,
            @PathVariable String username,
            @PathVariable String status) {
        
        alunoService.alterarStatus(academia, username, status);
        return ResponseEntity.ok().build();
    }
    
    // DELETE: Desativar aluno
    @DeleteMapping("/{academia}/{username}")
    public ResponseEntity<Void> desativarAluno(
            @PathVariable String academia,
            @PathVariable String username) {
        
        alunoService.desativarAluno(academia, username);
        return ResponseEntity.noContent().build();
    }
}
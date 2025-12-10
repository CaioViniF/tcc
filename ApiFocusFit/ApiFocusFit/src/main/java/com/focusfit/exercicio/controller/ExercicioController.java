package com.focusfit.exercicio.controller;

import com.focusfit.exercicio.model.Exercicio;
import com.focusfit.exercicio.service.ExercicioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/exercicios")
@CrossOrigin(origins = "*")
public class ExercicioController {
    
    @Autowired
    private ExercicioService exercicioService;
    
    private static final String ACADEMIA_PADRAO = "0000000019";
    
    // GET: Listar todos os exercícios da academia padrão
    @GetMapping("/listarTodos")
    public ResponseEntity<List<Exercicio>> listarTodos() {
        List<Exercicio> exercicios = exercicioService.listarPorAcademia(ACADEMIA_PADRAO);
        return ResponseEntity.ok(exercicios);
    }
    
    // GET: Listar exercícios ativos da academia padrão
    @GetMapping("/listarAtivos")
    public ResponseEntity<List<Exercicio>> listarAtivos() {
        List<Exercicio> exercicios = exercicioService.listarAtivosPorAcademia(ACADEMIA_PADRAO);
        return ResponseEntity.ok(exercicios);
    }
    
    // GET: Buscar exercício por código na academia padrão
    @GetMapping("/{codigo}")
    public ResponseEntity<Exercicio> buscarExercicio(@PathVariable String codigo) {
        Optional<Exercicio> exercicio = exercicioService.buscarPorId(ACADEMIA_PADRAO, codigo);
        return exercicio.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }
    
    // GET: Listar exercícios por academia (genérico)
    @GetMapping("/academia/{academia}")
    public ResponseEntity<List<Exercicio>> listarPorAcademia(@PathVariable String academia) {
        List<Exercicio> exercicios = exercicioService.listarPorAcademia(academia);
        return ResponseEntity.ok(exercicios);
    }
    
    // GET: Listar exercícios ativos por academia (genérico)
    @GetMapping("/academia/{academia}/ativos")
    public ResponseEntity<List<Exercicio>> listarAtivosPorAcademia(@PathVariable String academia) {
        List<Exercicio> exercicios = exercicioService.listarAtivosPorAcademia(academia);
        return ResponseEntity.ok(exercicios);
    }
    
    // GET: Buscar exercício por academia e código (genérico)
    @GetMapping("/academia/{academia}/codigo/{codigo}")
    public ResponseEntity<Exercicio> buscarExercicioCompleto(
            @PathVariable String academia,
            @PathVariable String codigo) {
        
        Optional<Exercicio> exercicio = exercicioService.buscarPorId(academia, codigo);
        return exercicio.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }
    
    // GET: Buscar exercícios por tipo na academia padrão
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<Exercicio>> buscarPorTipo(@PathVariable String tipo) {
        List<Exercicio> exercicios = exercicioService.buscarPorTipo(ACADEMIA_PADRAO, tipo);
        return ResponseEntity.ok(exercicios);
    }
    
    // GET: Buscar exercícios ativos por tipo na academia padrão
    @GetMapping("/tipo/{tipo}/ativos")
    public ResponseEntity<List<Exercicio>> buscarAtivosPorTipo(@PathVariable String tipo) {
        List<Exercicio> exercicios = exercicioService.buscarAtivosPorTipo(ACADEMIA_PADRAO, tipo);
        return ResponseEntity.ok(exercicios);
    }
    
    // GET: Buscar exercícios por dias de treino na academia padrão
    @GetMapping("/dias-treino/{diasTreino}")
    public ResponseEntity<List<Exercicio>> buscarPorDiasTreino(@PathVariable String diasTreino) {
        List<Exercicio> exercicios = exercicioService.buscarPorDiasTreino(ACADEMIA_PADRAO, diasTreino);
        return ResponseEntity.ok(exercicios);
    }
    
    // GET: Buscar exercícios por descrição na academia padrão
    @GetMapping("/buscar")
    public ResponseEntity<List<Exercicio>> buscarPorDescricao(
            @RequestParam(required = false) String descricao) {
        
        List<Exercicio> exercicios = exercicioService.buscarPorDescricao(ACADEMIA_PADRAO, descricao);
        return ResponseEntity.ok(exercicios);
    }
    
    // GET: Listar tipos distintos na academia padrão
    @GetMapping("/tipos")
    public ResponseEntity<List<String>> listarTiposDistintos() {
        List<String> tipos = exercicioService.listarTiposDistintos(ACADEMIA_PADRAO);
        return ResponseEntity.ok(tipos);
    }
    
    // GET: Listar dias de treino distintos na academia padrão
    @GetMapping("/dias-treino")
    public ResponseEntity<List<String>> listarDiasTreinoDistintos() {
        List<String> diasTreino = exercicioService.listarDiasTreinoDistintos(ACADEMIA_PADRAO);
        return ResponseEntity.ok(diasTreino);
    }
    
    // GET: Gerar próximo código na academia padrão
    @GetMapping("/proximo-codigo")
    public ResponseEntity<String> gerarProximoCodigo(
            @RequestParam(required = false, defaultValue = "EX") String prefixo) {
        
        String proximoCodigo = exercicioService.gerarProximoCodigo(ACADEMIA_PADRAO, prefixo);
        return ResponseEntity.ok(proximoCodigo);
    }
    
    // GET: Verificar se exercício existe na academia padrão
    @GetMapping("/codigo/{codigo}/existe")
    public ResponseEntity<Boolean> exercicioExiste(@PathVariable String codigo) {
        boolean existe = exercicioService.existe(ACADEMIA_PADRAO, codigo);
        return ResponseEntity.ok(existe);
    }
    
    // POST: Criar exercício na academia padrão
    @PostMapping
    public ResponseEntity<Exercicio> criarExercicio(@Valid @RequestBody Exercicio exercicio) {
        try {
            // Define a academia padrão
            exercicio.setAcademia(ACADEMIA_PADRAO);
            Exercicio novoExercicio = exercicioService.salvar(exercicio);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoExercicio);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    // PUT: Atualizar exercício na academia padrão
    @PutMapping("/{codigo}")
    public ResponseEntity<Exercicio> atualizarExercicio(
            @PathVariable String codigo,
            @Valid @RequestBody Exercicio exercicio) {
        
        try {
            // Garante que a academia e código correspondem
            exercicio.setAcademia(ACADEMIA_PADRAO);
            exercicio.setCodigo(codigo);
            
            Exercicio exercicioAtualizado = exercicioService.atualizar(exercicio);
            return ResponseEntity.ok(exercicioAtualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // PATCH: Ativar exercício na academia padrão
    @PatchMapping("/{codigo}/ativar")
    public ResponseEntity<Exercicio> ativarExercicio(@PathVariable String codigo) {
        try {
            Exercicio exercicioAtivado = exercicioService.ativar(ACADEMIA_PADRAO, codigo);
            return ResponseEntity.ok(exercicioAtivado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // PATCH: Inativar exercício na academia padrão
    @PatchMapping("/{codigo}/inativar")
    public ResponseEntity<Exercicio> inativarExercicio(@PathVariable String codigo) {
        try {
            Exercicio exercicioInativado = exercicioService.inativar(ACADEMIA_PADRAO, codigo);
            return ResponseEntity.ok(exercicioInativado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // DELETE: Excluir exercício logicamente na academia padrão
    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> excluirExercicioLogico(@PathVariable String codigo) {
        try {
            exercicioService.excluirLogicamente(ACADEMIA_PADRAO, codigo);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // DELETE: Excluir exercício fisicamente na academia padrão
    @DeleteMapping("/{codigo}/fisico")
    public ResponseEntity<Void> excluirExercicioFisico(@PathVariable String codigo) {
        try {
            exercicioService.excluir(ACADEMIA_PADRAO, codigo);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // POST: Clonar exercício na academia padrão
    @PostMapping("/{codigo}/clonar")
    public ResponseEntity<Exercicio> clonarExercicio(
            @PathVariable String codigo,
            @RequestParam(required = false) String novoCodigo) {
        
        try {
            if (novoCodigo == null || novoCodigo.trim().isEmpty()) {
                novoCodigo = exercicioService.gerarProximoCodigo(ACADEMIA_PADRAO, "EX");
            }
            
            Exercicio exercicioClonado = exercicioService.clonar(ACADEMIA_PADRAO, codigo, novoCodigo);
            return ResponseEntity.status(HttpStatus.CREATED).body(exercicioClonado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // GET: Exportar exercícios ativos da academia padrão
    @GetMapping("/exportar")
    public ResponseEntity<List<Exercicio>> exportarExerciciosAtivos() {
        List<Exercicio> exercicios = exercicioService.exportarExerciciosAtivos(ACADEMIA_PADRAO);
        return ResponseEntity.ok(exercicios);
    }
}
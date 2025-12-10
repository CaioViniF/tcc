package com.focusfit.alunoexercicio.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.focusfit.alunoexercicio.repository.AlunoExercicioRepository;
import com.focusfit.alunoexercico.model.AlunoExercicio;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AlunoExercicioService {
    
    private final AlunoExercicioRepository repository;
    
    public AlunoExercicioService(AlunoExercicioRepository repository) {
        this.repository = repository;
    }
    
    // ADICIONE ESTE MÉTODO
    public List<AlunoExercicio> listarTodos() {
        return repository.findAll();
    }
    
    @Transactional
    public AlunoExercicio salvar(AlunoExercicio exercicio) {
        if (exercicio.getDataHoraInclusao() == null) {
            exercicio.setDataHoraInclusao(LocalDateTime.now());
        }
        exercicio.setDataHoraAlteracao(LocalDateTime.now());
        
        if (exercicio.getStatus() == null) {
            exercicio.setStatus("1");
        }
        
        return repository.save(exercicio);
    }
    
    public Optional<AlunoExercicio> buscarPorId(String academia, String username, String exercicio) {
        return repository.findByAcademiaAndUsernameAndExercicio(academia, username, exercicio);
    }
    
    public List<AlunoExercicio> buscarPorAluno(String academia, String username) {
        return repository.findByAcademiaAndUsername(academia, username);
    }
    
    public List<AlunoExercicio> buscarAtivosPorAluno(String academia, String username) {
        return repository.findExerciciosAtivosPorAluno(academia, username);
    }
    
    @Transactional
    public void deletar(String academia, String username, String exercicio) {
        repository.deleteByAcademiaAndUsernameAndExercicio(academia, username, exercicio);
    }
    
    // ADICIONE ESTE MÉTODO TAMBÉM (para o PATCH /status)
    @Transactional
    public void atualizarStatus(String academia, String username, String exercicio, String status) {
        Optional<AlunoExercicio> optional = buscarPorId(academia, username, exercicio);
        if (optional.isPresent()) {
            AlunoExercicio e = optional.get();
            e.setStatus(status);
            e.setDataHoraAlteracao(LocalDateTime.now());
            e.setDataHoraStatus(LocalDateTime.now());
            repository.save(e);
        }
    }
}
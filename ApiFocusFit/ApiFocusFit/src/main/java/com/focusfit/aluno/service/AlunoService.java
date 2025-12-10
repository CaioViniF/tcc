package com.focusfit.aluno.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.focusfit.aluno.model.Aluno;
import com.focusfit.aluno.repository.AlunoRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AlunoService {
    
    @Autowired
    private AlunoRepository alunoRepository;
    
    // Criar aluno
    @Transactional
    public Aluno criarAluno(Aluno aluno) {
        aluno.calcularIMC();
        return alunoRepository.save(aluno);
    }
    
    // Atualizar aluno
    @Transactional
    public Aluno atualizarAluno(String academia, String username, Aluno alunoAtualizado) {
        return alunoRepository.findByAcademiaAndUsername(academia, username)
                .map(aluno -> {
                    aluno.setProfessor(alunoAtualizado.getProfessor());
                    aluno.setNome(alunoAtualizado.getNome());
                    aluno.setIdade(alunoAtualizado.getIdade());
                    aluno.setAltura(alunoAtualizado.getAltura());
                    aluno.setPeso(alunoAtualizado.getPeso());
                    aluno.setProposito(alunoAtualizado.getProposito());
                    aluno.setDiasTreino(alunoAtualizado.getDiasTreino());
                    aluno.setObservacao(alunoAtualizado.getObservacao());
                    aluno.setDataHoraAlteracao(LocalDateTime.now());
                    aluno.calcularIMC();
                    return alunoRepository.save(aluno);
                })
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));
    }
    
    // Buscar por ID
    public Optional<Aluno> buscarPorId(String academia, String username) {
        return alunoRepository.findByAcademiaAndUsername(academia, username);
    }
    
    // Listar todos
    public List<Aluno> listarTodos() {
        return alunoRepository.findAll();
    }
    
    // Listar por academia
    public List<Aluno> listarPorAcademia(String academia) {
        return alunoRepository.findByAcademia(academia);
    }
    
    // Listar por professor
    public List<Aluno> listarPorProfessor(String professor) {
        return alunoRepository.findByProfessor(professor);
    }
    
    // Alterar status
    @Transactional
    public void alterarStatus(String academia, String username, String status) {
        alunoRepository.findByAcademiaAndUsername(academia, username)
                .ifPresent(aluno -> {
                    aluno.setStatus(status);
                    aluno.setDataHoraStatus(LocalDateTime.now());
                    alunoRepository.save(aluno);
                });
    }
    
    // Desativar aluno
    @Transactional
    public void desativarAluno(String academia, String username) {
        alunoRepository.findByAcademiaAndUsername(academia, username)
                .ifPresent(aluno -> {
                    aluno.setEnabled("0");
                    aluno.setDataHoraAlteracao(LocalDateTime.now());
                    alunoRepository.save(aluno);
                });
    }
    
    // Buscar por nome
    public List<Aluno> buscarPorNome(String nome) {
        return alunoRepository.findByNomeContainingIgnoreCase(nome);
    }
    
    // Listar ativos
    public List<Aluno> listarAtivos() {
        return alunoRepository.findByStatusAndEnabled("1", "1");
    }
}
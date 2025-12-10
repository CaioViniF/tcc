package com.focusfit.aluno.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.focusfit.aluno.model.Aluno;
import com.focusfit.aluno.model.AlunoId;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlunoRepository extends JpaRepository<Aluno, AlunoId> {
    
    // Buscar por chave primária composta
    Optional<Aluno> findByAcademiaAndUsername(String academia, String username);
    
    // Listar por academia
    List<Aluno> findByAcademia(String academia);
    
    // Listar por professor
    List<Aluno> findByProfessor(String professor);
    
    // Listar por status
    List<Aluno> findByStatus(String status);
    
    // Buscar por nome (case insensitive)
    List<Aluno> findByNomeContainingIgnoreCase(String nome);
    
    // Buscar alunos ativos
    List<Aluno> findByStatusAndEnabled(String status, String enabled);
    
    // Contar por academia
    Long countByAcademia(String academia);
    
    // Buscar por faixa de IMC
    @Query("SELECT a FROM Aluno a WHERE a.imc BETWEEN :minIMC AND :maxIMC")
    List<Aluno> findByIMCBetween(@Param("minIMC") Double minIMC, @Param("maxIMC") Double maxIMC);
    
    // Buscar por faixa de idade
    @Query("SELECT a FROM Aluno a WHERE a.idade BETWEEN :minIdade AND :maxIdade")
    List<Aluno> findByIdadeBetween(@Param("minIdade") Integer minIdade, @Param("maxIdade") Integer maxIdade);
}
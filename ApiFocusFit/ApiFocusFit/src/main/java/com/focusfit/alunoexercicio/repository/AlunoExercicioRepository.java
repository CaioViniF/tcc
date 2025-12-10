package com.focusfit.alunoexercicio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.focusfit.alunoexercico.model.AlunoExercicio;
import com.focusfit.alunoexercico.model.AlunoExercicioId;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlunoExercicioRepository extends JpaRepository<AlunoExercicio, AlunoExercicioId> {
    
    // Buscar exercício por academia, username e exercicio (usando a chave composta)
    Optional<AlunoExercicio> findByAcademiaAndUsernameAndExercicio(String academia, String username, String exercicio);
    
    // Buscar todos os exercícios de um aluno
    List<AlunoExercicio> findByAcademiaAndUsername(String academia, String username);
    
    // Buscar exercícios ativos de um aluno
    @Query("SELECT ae FROM AlunoExercicio ae WHERE ae.academia = :academia AND ae.username = :username AND ae.status = '1' AND ae.enabled = '1'")
    List<AlunoExercicio> findExerciciosAtivosPorAluno(@Param("academia") String academia, 
                                                     @Param("username") String username);
    
    // Buscar exercícios de um aluno para um dia específico
    @Query("SELECT ae FROM AlunoExercicio ae WHERE ae.academia = :academia AND ae.username = :username AND ae.diasTreino LIKE %:dia% AND ae.status = '1' AND ae.enabled = '1'")
    List<AlunoExercicio> findExerciciosPorAlunoEDia(@Param("academia") String academia, 
                                                   @Param("username") String username, 
                                                   @Param("dia") String dia);
    
    // Buscar todos os exercícios de uma academia
    List<AlunoExercicio> findByAcademia(String academia);
    
    // Buscar exercícios por professor
    List<AlunoExercicio> findByProfessor(String professor);
    
    // Buscar exercícios por academia e professor
    List<AlunoExercicio> findByAcademiaAndProfessor(String academia, String professor);
    
    // Buscar exercícios por tipo (nome do exercício)
    List<AlunoExercicio> findByExercicio(String exercicio);
    
    // Buscar exercícios por academia e tipo
    List<AlunoExercicio> findByAcademiaAndExercicio(String academia, String exercicio);
    
    // Buscar exercícios por status
    List<AlunoExercicio> findByStatus(String status);
    
    // Buscar exercícios por academia e status
    List<AlunoExercicio> findByAcademiaAndStatus(String academia, String status);
    
    // Buscar exercícios por dia de treino
    @Query("SELECT ae FROM AlunoExercicio ae WHERE ae.diasTreino LIKE %:dia%")
    List<AlunoExercicio> findByDiasTreinoContaining(@Param("dia") String dia);
    
    // Buscar exercícios por academia e dia de treino
    @Query("SELECT ae FROM AlunoExercicio ae WHERE ae.academia = :academia AND ae.diasTreino LIKE %:dia%")
    List<AlunoExercicio> findByAcademiaAndDiasTreinoContaining(@Param("academia") String academia, 
                                                              @Param("dia") String dia);
    
    // Buscar exercícios ativos por academia e dia de treino
    @Query("SELECT ae FROM AlunoExercicio ae WHERE ae.academia = :academia AND ae.diasTreino LIKE %:dia% AND ae.status = '1' AND ae.enabled = '1'")
    List<AlunoExercicio> findExerciciosAtivosPorAcademiaEDia(@Param("academia") String academia, 
                                                            @Param("dia") String dia);
    
    // Contar exercícios por aluno
    long countByAcademiaAndUsername(String academia, String username);
    
    // Contar exercícios ativos por aluno
    @Query("SELECT COUNT(ae) FROM AlunoExercicio ae WHERE ae.academia = :academia AND ae.username = :username AND ae.status = '1' AND ae.enabled = '1'")
    long countExerciciosAtivosPorAluno(@Param("academia") String academia, 
                                      @Param("username") String username);
    
    // Contar exercícios por academia
    long countByAcademia(String academia);
    
    // Verificar se exercício existe
    boolean existsByAcademiaAndUsernameAndExercicio(String academia, String username, String exercicio);
    
    // Buscar exercícios com observações não nulas
    List<AlunoExercicio> findByObservacaoIsNotNull();
    
    // Buscar exercícios por academia com observações não nulas
    List<AlunoExercicio> findByAcademiaAndObservacaoIsNotNull(String academia);
    
    // Buscar exercícios por série específica
    List<AlunoExercicio> findBySerie(String serie);
    
    // Buscar exercícios por repetição específica
    List<AlunoExercicio> findByRepeticao(String repeticao);
    
    // Buscar exercícios por duração específica
    List<AlunoExercicio> findByDuracao(String duracao);
    
    // Buscar exercícios por academia e série
    List<AlunoExercicio> findByAcademiaAndSerie(String academia, String serie);
    
    // Deletar exercícios por aluno
    void deleteByAcademiaAndUsername(String academia, String username);
    
    // Deletar exercício específico
    void deleteByAcademiaAndUsernameAndExercicio(String academia, String username, String exercicio);
    
    // Buscar exercícios por range de séries (ex: séries entre 3 e 5)
    @Query("SELECT ae FROM AlunoExercicio ae WHERE ae.serie BETWEEN :serieMin AND :serieMax")
    List<AlunoExercicio> findBySerieBetween(@Param("serieMin") String serieMin, 
                                           @Param("serieMax") String serieMax);
    
    // Buscar exercícios por academia e range de séries
    @Query("SELECT ae FROM AlunoExercicio ae WHERE ae.academia = :academia AND ae.serie BETWEEN :serieMin AND :serieMax")
    List<AlunoExercicio> findByAcademiaAndSerieBetween(@Param("academia") String academia, 
                                                      @Param("serieMin") String serieMin, 
                                                      @Param("serieMax") String serieMax);
}
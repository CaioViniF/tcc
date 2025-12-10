package com.focusfit.exercicio.repository;

import com.focusfit.exercicio.model.Exercicio;
import com.focusfit.exercicio.model.ExercicioId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExercicioRepository extends JpaRepository<Exercicio, ExercicioId> {
    
    // Buscar exercício por academia e código
    Optional<Exercicio> findByAcademiaAndCodigo(String academia, String codigo);
    
    // Listar exercícios por academia
    List<Exercicio> findByAcademia(String academia);
    
    // Listar exercícios por academia e status
    List<Exercicio> findByAcademiaAndStatus(String academia, String status);
    
    // Listar exercícios por academia e enabled
    List<Exercicio> findByAcademiaAndEnabled(String academia, String enabled);
    
    // Listar exercícios por academia, status e enabled
    List<Exercicio> findByAcademiaAndStatusAndEnabled(String academia, String status, String enabled);
    
    // Listar exercícios por academia e tipo
    List<Exercicio> findByAcademiaAndTipo(String academia, String tipo);
    
    // Listar exercícios por academia, tipo, status e enabled
    List<Exercicio> findByAcademiaAndTipoAndStatusAndEnabled(String academia, String tipo, String status, String enabled);
    
    // Listar exercícios por academia e dias de treino
    List<Exercicio> findByAcademiaAndDiasTreino(String academia, String diasTreino);
    
    // Buscar exercícios por academia e descrição (usando LIKE)
    List<Exercicio> findByAcademiaAndDescricaoContainingIgnoreCase(String academia, String descricao);
    
    // Buscar exercícios por academia e parte da descrição
    @Query("SELECT e FROM Exercicio e WHERE e.academia = :academia AND LOWER(e.descricao) LIKE LOWER(CONCAT('%', :descricao, '%'))")
    List<Exercicio> findByAcademiaAndDescricaoLike(@Param("academia") String academia, @Param("descricao") String descricao);
    
    // Contar exercícios por academia
    long countByAcademia(String academia);
    
    // Contar exercícios por academia e status
    long countByAcademiaAndStatus(String academia, String status);
    
    // Verificar se existe exercício por academia e código
    boolean existsByAcademiaAndCodigo(String academia, String codigo);
    
    // Deletar exercício por academia e código
    void deleteByAcademiaAndCodigo(String academia, String codigo);
    
    // Buscar exercícios por academia e lista de códigos
    List<Exercicio> findByAcademiaAndCodigoIn(String academia, List<String> codigos);
    
    // Buscar exercícios por academia, tipo e dias de treino
    List<Exercicio> findByAcademiaAndTipoAndDiasTreino(String academia, String tipo, String diasTreino);
    
    // Buscar exercícios ativos por academia, tipo e dias de treino
    List<Exercicio> findByAcademiaAndTipoAndDiasTreinoAndStatusAndEnabled(
            String academia, String tipo, String diasTreino, String status, String enabled);
    
    // Buscar próximo código disponível por academia
    @Query("SELECT MAX(e.codigo) FROM Exercicio e WHERE e.academia = :academia AND e.codigo LIKE :prefix%")
    Optional<String> findMaxCodigoByAcademiaAndCodigoStartingWith(
            @Param("academia") String academia, @Param("prefix") String prefix);
    
    // Buscar todos os tipos de exercícios distintos por academia
    @Query("SELECT DISTINCT e.tipo FROM Exercicio e WHERE e.academia = :academia AND e.tipo IS NOT NULL ORDER BY e.tipo")
    List<String> findDistinctTiposByAcademia(@Param("academia") String academia);
    
    // Buscar todos os dias de treino distintos por academia
    @Query("SELECT DISTINCT e.diasTreino FROM Exercicio e WHERE e.academia = :academia AND e.diasTreino IS NOT NULL ORDER BY e.diasTreino")
    List<String> findDistinctDiasTreinoByAcademia(@Param("academia") String academia);
    
    // Buscar exercícios por academia com paginação (exemplo)
    // Page<Exercicio> findByAcademia(String academia, Pageable pageable);
    
    // Buscar exercícios ativos ordenados por código
    List<Exercicio> findByAcademiaAndStatusAndEnabledOrderByCodigoAsc(
            String academia, String status, String enabled);
    
    // Buscar exercícios ativos ordenados por tipo e código
    List<Exercicio> findByAcademiaAndStatusAndEnabledOrderByTipoAscCodigoAsc(
            String academia, String status, String enabled);
}
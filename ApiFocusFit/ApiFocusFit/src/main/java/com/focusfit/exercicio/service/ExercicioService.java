package com.focusfit.exercicio.service;


import com.focusfit.exercicio.model.Exercicio;
import com.focusfit.exercicio.repository.ExercicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExercicioService {
    
    @Autowired
    private ExercicioRepository exercicioRepository;
    
    // Operações CRUD básicas
    
    public Exercicio salvar(Exercicio exercicio) {
        validarExercicio(exercicio);
        exercicio.prePersist(); // Atualiza datas automaticamente
        return exercicioRepository.save(exercicio);
    }
    
    public Exercicio atualizar(Exercicio exercicio) {
        validarExercicio(exercicio);
        // Garante que a data de inclusão seja mantida
        if (exercicio.getDataHoraInclusao() == null) {
            Exercicio existente = buscarPorId(exercicio.getAcademia(), exercicio.getCodigo())
                .orElseThrow(() -> new RuntimeException("Exercício não encontrado"));
            exercicio.setDataHoraInclusao(existente.getDataHoraInclusao());
        }
        exercicio.prePersist(); // Atualiza data de alteração
        return exercicioRepository.save(exercicio);
    }
    
    @Transactional(readOnly = true)
    public Optional<Exercicio> buscarPorId(String academia, String codigo) {
        return exercicioRepository.findByAcademiaAndCodigo(academia, codigo);
    }
    
    @Transactional(readOnly = true)
    public List<Exercicio> listarPorAcademia(String academia) {
        return exercicioRepository.findByAcademia(academia);
    }
    
    @Transactional(readOnly = true)
    public List<Exercicio> listarAtivosPorAcademia(String academia) {
        return exercicioRepository.findByAcademiaAndStatusAndEnabled(academia, "1", "1");
    }
    
    public void excluir(String academia, String codigo) {
        exercicioRepository.deleteByAcademiaAndCodigo(academia, codigo);
    }
    
    public void excluirLogicamente(String academia, String codigo) {
        Exercicio exercicio = buscarPorId(academia, codigo)
            .orElseThrow(() -> new RuntimeException("Exercício não encontrado"));
        exercicio.setStatus("0");
        exercicio.setEnabled("0");
        exercicioRepository.save(exercicio);
    }
    
    // Operações de negócio específicas
    
    public Exercicio ativar(String academia, String codigo) {
        Exercicio exercicio = buscarPorId(academia, codigo)
            .orElseThrow(() -> new RuntimeException("Exercício não encontrado"));
        exercicio.setStatus("1");
        exercicio.setEnabled("1");
        return exercicioRepository.save(exercicio);
    }
    
    public Exercicio inativar(String academia, String codigo) {
        Exercicio exercicio = buscarPorId(academia, codigo)
            .orElseThrow(() -> new RuntimeException("Exercício não encontrado"));
        exercicio.setStatus("0");
        exercicio.setEnabled("1");
        return exercicioRepository.save(exercicio);
    }
    
    public Exercicio desabilitar(String academia, String codigo) {
        Exercicio exercicio = buscarPorId(academia, codigo)
            .orElseThrow(() -> new RuntimeException("Exercício não encontrado"));
        exercicio.setEnabled("0");
        return exercicioRepository.save(exercicio);
    }
    
    public Exercicio habilitar(String academia, String codigo) {
        Exercicio exercicio = buscarPorId(academia, codigo)
            .orElseThrow(() -> new RuntimeException("Exercício não encontrado"));
        exercicio.setEnabled("1");
        return exercicioRepository.save(exercicio);
    }
    
    // Buscas específicas
    
    @Transactional(readOnly = true)
    public List<Exercicio> buscarPorTipo(String academia, String tipo) {
        return exercicioRepository.findByAcademiaAndTipo(academia, tipo);
    }
    
    @Transactional(readOnly = true)
    public List<Exercicio> buscarAtivosPorTipo(String academia, String tipo) {
        return exercicioRepository.findByAcademiaAndTipoAndStatusAndEnabled(academia, tipo, "1", "1");
    }
    
    @Transactional(readOnly = true)
    public List<Exercicio> buscarPorDiasTreino(String academia, String diasTreino) {
        return exercicioRepository.findByAcademiaAndDiasTreino(academia, diasTreino);
    }
    
    // Método removido devido a erro no repositório
    // @Transactional(readOnly = true)
    // public List<Exercicio> buscarAtivosPorDiasTreino(String academia, String diasTreino) {
    //     return exercicioRepository.findByAcademiaAndDiasTreinoAndStatusAndEnabled(academia, diasTreino, "1", "1");
    // }
    
    @Transactional(readOnly = true)
    public List<Exercicio> buscarPorDescricao(String academia, String descricao) {
        if (!StringUtils.hasText(descricao)) {
            return listarPorAcademia(academia);
        }
        return exercicioRepository.findByAcademiaAndDescricaoContainingIgnoreCase(academia, descricao);
    }
    
    @Transactional(readOnly = true)
    public List<Exercicio> buscarPorTipoEDiasTreino(String academia, String tipo, String diasTreino) {
        return exercicioRepository.findByAcademiaAndTipoAndDiasTreino(academia, tipo, diasTreino);
    }
    
    @Transactional(readOnly = true)
    public List<Exercicio> buscarAtivosPorTipoEDiasTreino(String academia, String tipo, String diasTreino) {
        // Filtra manualmente os ativos
        return exercicioRepository.findByAcademiaAndTipoAndDiasTreino(academia, tipo, diasTreino)
            .stream()
            .filter(e -> "1".equals(e.getStatus()) && "1".equals(e.getEnabled()))
            .collect(Collectors.toList());
    }
    
    // Consultas úteis
    
    @Transactional(readOnly = true)
    public boolean existe(String academia, String codigo) {
        return exercicioRepository.existsByAcademiaAndCodigo(academia, codigo);
    }
    
    @Transactional(readOnly = true)
    public long contarPorAcademia(String academia) {
        return exercicioRepository.countByAcademia(academia);
    }
    
    @Transactional(readOnly = true)
    public long contarAtivosPorAcademia(String academia) {
        return exercicioRepository.countByAcademiaAndStatus(academia, "1");
    }
    
    @Transactional(readOnly = true)
    public List<String> listarTiposDistintos(String academia) {
        return exercicioRepository.findDistinctTiposByAcademia(academia);
    }
    
    @Transactional(readOnly = true)
    public List<String> listarDiasTreinoDistintos(String academia) {
        return exercicioRepository.findDistinctDiasTreinoByAcademia(academia);
    }
    
    @Transactional(readOnly = true)
    public List<Exercicio> buscarPorCodigos(String academia, List<String> codigos) {
        return exercicioRepository.findByAcademiaAndCodigoIn(academia, codigos);
    }
    
    // Gerar próximo código
    public String gerarProximoCodigo(String academia, String prefixo) {
        if (!StringUtils.hasText(prefixo)) {
            prefixo = "EX";
        }
        
        Optional<String> ultimoCodigo = exercicioRepository.findMaxCodigoByAcademiaAndCodigoStartingWith(academia, prefixo);
        
        if (ultimoCodigo.isPresent() && StringUtils.hasText(ultimoCodigo.get())) {
            String codigo = ultimoCodigo.get();
            try {
                // Extrai a parte numérica
                String numeroStr = codigo.substring(prefixo.length());
                int numero = Integer.parseInt(numeroStr);
                numero++; // Incrementa
                // Formata com zeros à esquerda
                return String.format("%s%03d", prefixo, numero);
            } catch (NumberFormatException e) {
                // Se não conseguir parsear, começa do 001
                return String.format("%s%03d", prefixo, 1);
            }
        }
        
        // Primeiro código
        return String.format("%s%03d", prefixo, 1);
    }
    
    // Validações
    private void validarExercicio(Exercicio exercicio) {
        if (!StringUtils.hasText(exercicio.getAcademia())) {
            throw new IllegalArgumentException("Academia é obrigatória");
        }
        if (!StringUtils.hasText(exercicio.getCodigo())) {
            throw new IllegalArgumentException("Código é obrigatório");
        }
        if (!StringUtils.hasText(exercicio.getDescricao())) {
            throw new IllegalArgumentException("Descrição é obrigatória");
        }
        
        // Valida formato do código (opcional)
        if (!exercicio.getCodigo().matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("Código deve conter apenas letras e números");
        }
    }
    
    // Operações em lote
    public List<Exercicio> salvarTodos(List<Exercicio> exercicios) {
        if (exercicios == null || exercicios.isEmpty()) {
            return List.of();
        }
        
        // Valida todos os exercícios
        for (Exercicio exercicio : exercicios) {
            validarExercicio(exercicio);
            exercicio.prePersist();
        }
        
        return exercicioRepository.saveAll(exercicios);
    }
    
    public void atualizarDiasTreinoEmLote(String academia, List<String> codigos, String diasTreino) {
        if (codigos == null || codigos.isEmpty()) {
            return;
        }
        
        List<Exercicio> exercicios = exercicioRepository.findByAcademiaAndCodigoIn(academia, codigos);
        LocalDateTime agora = LocalDateTime.now();
        
        for (Exercicio exercicio : exercicios) {
            exercicio.setDiasTreino(diasTreino);
            exercicio.setDataHoraAlteracao(agora);
        }
        
        exercicioRepository.saveAll(exercicios);
    }
    
    public void ativarEmLote(String academia, List<String> codigos) {
        if (codigos == null || codigos.isEmpty()) {
            return;
        }
        
        List<Exercicio> exercicios = exercicioRepository.findByAcademiaAndCodigoIn(academia, codigos);
        LocalDateTime agora = LocalDateTime.now();
        
        for (Exercicio exercicio : exercicios) {
            exercicio.setStatus("1");
            exercicio.setEnabled("1");
            exercicio.setDataHoraStatus(agora);
            exercicio.setDataHoraAlteracao(agora);
        }
        
        exercicioRepository.saveAll(exercicios);
    }
    
    public void inativarEmLote(String academia, List<String> codigos) {
        if (codigos == null || codigos.isEmpty()) {
            return;
        }
        
        List<Exercicio> exercicios = exercicioRepository.findByAcademiaAndCodigoIn(academia, codigos);
        LocalDateTime agora = LocalDateTime.now();
        
        for (Exercicio exercicio : exercicios) {
            exercicio.setStatus("0");
            exercicio.setDataHoraStatus(agora);
            exercicio.setDataHoraAlteracao(agora);
        }
        
        exercicioRepository.saveAll(exercicios);
    }
    
    // Clone de exercício
    public Exercicio clonar(String academia, String codigoOrigem, String novoCodigo) {
        Exercicio original = buscarPorId(academia, codigoOrigem)
            .orElseThrow(() -> new RuntimeException("Exercício original não encontrado"));
        
        if (existe(academia, novoCodigo)) {
            throw new RuntimeException("Já existe um exercício com o código: " + novoCodigo);
        }
        
        Exercicio clone = new Exercicio();
        clone.setAcademia(academia);
        clone.setCodigo(novoCodigo);
        clone.setDescricao(original.getDescricao() + " (Cópia)");
        clone.setTipo(original.getTipo());
        clone.setSerie(original.getSerie());
        clone.setRepeticao(original.getRepeticao());
        clone.setDuracao(original.getDuracao());
        clone.setDiasTreino(original.getDiasTreino());
        clone.setObservacao(original.getObservacao());
        clone.setStatus("1");
        clone.setEnabled("1");
        
        return salvar(clone);
    }
    
    // Exportar exercícios
    @Transactional(readOnly = true)
    public List<Exercicio> exportarExerciciosAtivos(String academia) {
        return exercicioRepository.findByAcademiaAndStatusAndEnabledOrderByTipoAscCodigoAsc(academia, "1", "1");
    }
    
    // Método auxiliar para buscar ativos por dias de treino (alternativa)
    @Transactional(readOnly = true)
    public List<Exercicio> buscarAtivosPorDiasTreino(String academia, String diasTreino) {
        // Filtra manualmente os ativos
        return exercicioRepository.findByAcademiaAndDiasTreino(academia, diasTreino)
            .stream()
            .filter(e -> "1".equals(e.getStatus()) && "1".equals(e.getEnabled()))
            .collect(Collectors.toList());
    }
}


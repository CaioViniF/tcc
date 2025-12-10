package com.focusfit.alunoexercico.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

@Entity
@Table(name = "alunoexercicio")
@IdClass(AlunoExercicioId.class)
public class AlunoExercicio {
    
    @Id
    @JsonProperty("academia")
    @Column(name = "academia", length = 10, nullable = false)
    @NotBlank(message = "Academia é obrigatória")
    private String academia;
    
    @Id
    @JsonProperty("username")
    @Column(name = "username", length = 100, nullable = false)
    @NotBlank(message = "Username é obrigatório")
    private String username;
    
    @Id
    @JsonProperty("exercicio")
    @Column(name = "exercicio", length = 100, nullable = false)
    @NotBlank(message = "Exercício é obrigatório")
    private String exercicio;
    
    @JsonProperty("professor")
    @Column(name = "professor", length = 100)
    private String professor;
    
    @JsonProperty("serie")
    @Column(name = "serie", length = 20)
    private String serie;
    
    @JsonProperty("repeticao")
    @Column(name = "repeticao", length = 20)
    private String repeticao;
    
    @JsonProperty("duracao")
    @Column(name = "duracao", length = 20)
    private String duracao;
    
    @JsonProperty("diastreino")
    @Column(name = "diastreino", length = 10)
    private String diasTreino;
    
    @JsonProperty("obs")
    @Column(name = "obs", columnDefinition = "TEXT")
    private String observacao;
    
    @JsonProperty("status")
    @Column(name = "status", length = 2)
    private String status = "1";
    
    @JsonProperty("enabled")
    @Column(name = "enabled", length = 2)
    private String enabled = "1";
    
    @JsonProperty("dthrstatus")
    @Column(name = "dthrstatus")
    private LocalDateTime dataHoraStatus;
    
    @JsonProperty("dthrinclusao")
    @Column(name = "dthrinclusao")
    private LocalDateTime dataHoraInclusao;
    
    @JsonProperty("dthralteracao")
    @Column(name = "dthralteracao")
    private LocalDateTime dataHoraAlteracao;
    
    // Construtores
    public AlunoExercicio() {
        this.dataHoraInclusao = LocalDateTime.now();
        this.dataHoraAlteracao = LocalDateTime.now();
        this.dataHoraStatus = LocalDateTime.now();
    }
    
    // Construtor com parâmetros principais
    public AlunoExercicio(String academia, String username, String exercicio) {
        this();
        this.academia = academia;
        this.username = username;
        this.exercicio = exercicio;
    }
    
    // Getters e Setters
    public String getAcademia() { return academia; }
    public void setAcademia(String academia) { this.academia = academia; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getExercicio() { return exercicio; }
    public void setExercicio(String exercicio) { this.exercicio = exercicio; }
    
    public String getProfessor() { return professor; }
    public void setProfessor(String professor) { this.professor = professor; }
    
    public String getSerie() { return serie; }
    public void setSerie(String serie) { this.serie = serie; }
    
    public String getRepeticao() { return repeticao; }
    public void setRepeticao(String repeticao) { this.repeticao = repeticao; }
    
    public String getDuracao() { return duracao; }
    public void setDuracao(String duracao) { this.duracao = duracao; }
    
    public String getDiasTreino() { return diasTreino; }
    public void setDiasTreino(String diasTreino) { this.diasTreino = diasTreino; }
    
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { 
        this.status = status; 
        this.dataHoraStatus = LocalDateTime.now();
    }
    
    public String getEnabled() { return enabled; }
    public void setEnabled(String enabled) { this.enabled = enabled; }
    
    public LocalDateTime getDataHoraStatus() { return dataHoraStatus; }
    public void setDataHoraStatus(LocalDateTime dataHoraStatus) { this.dataHoraStatus = dataHoraStatus; }
    
    public LocalDateTime getDataHoraInclusao() { return dataHoraInclusao; }
    public void setDataHoraInclusao(LocalDateTime dataHoraInclusao) { this.dataHoraInclusao = dataHoraInclusao; }
    
    public LocalDateTime getDataHoraAlteracao() { return dataHoraAlteracao; }
    public void setDataHoraAlteracao(LocalDateTime dataHoraAlteracao) { this.dataHoraAlteracao = dataHoraAlteracao; }
    
    // Métodos de comparação dos dias de treino
    public boolean isDiasTreinoIgual(String outroDiasTreino) {
        if (this.diasTreino == null && outroDiasTreino == null) return true;
        if (this.diasTreino == null || outroDiasTreino == null) return false;
        return this.diasTreino.equals(outroDiasTreino);
    }
    
    public boolean isDiasTreinoSimilar(String outroDiasTreino) {
        if (this.diasTreino == null || outroDiasTreino == null) return false;
        return this.diasTreino.contains(outroDiasTreino) || 
               outroDiasTreino.contains(this.diasTreino);
    }
    
    // Método para verificar se o exercício está ativo para um dia específico
    public boolean isAtivoParaDia(String dia) {
        if (diasTreino == null || dia == null || !"1".equals(status) || !"1".equals(enabled)) {
            return false;
        }
        return diasTreino.contains(dia);
    }
    
    // Método para obter carga total (série x repetição)
    public String getCargaTotal() {
        if (serie != null && repeticao != null) {
            try {
                int s = Integer.parseInt(serie);
                int r = Integer.parseInt(repeticao);
                return String.valueOf(s * r);
            } catch (NumberFormatException e) {
                return serie + "x" + repeticao;
            }
        }
        return null;
    }
    
    @PrePersist
    @PreUpdate
    public void prePersist() {
        if (dataHoraInclusao == null) {
            dataHoraInclusao = LocalDateTime.now();
        }
        dataHoraAlteracao = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "AlunoExercicio{" +
                "academia='" + academia + '\'' +
                ", username='" + username + '\'' +
                ", exercicio='" + exercicio + '\'' +
                ", serie='" + serie + '\'' +
                ", repeticao='" + repeticao + '\'' +
                ", diasTreino='" + diasTreino + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        AlunoExercicio that = (AlunoExercicio) o;
        
        if (!academia.equals(that.academia)) return false;
        if (!username.equals(that.username)) return false;
        return exercicio.equals(that.exercicio);
    }
    
    @Override
    public int hashCode() {
        int result = academia.hashCode();
        result = 31 * result + username.hashCode();
        result = 31 * result + exercicio.hashCode();
        return result;
    }
}
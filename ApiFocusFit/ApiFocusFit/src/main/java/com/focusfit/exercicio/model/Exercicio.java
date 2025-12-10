package com.focusfit.exercicio.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

@Entity
@Table(name = "exercicio")
@IdClass(ExercicioId.class)
public class Exercicio {
    
    @Id
    @JsonProperty("academia")
    @Column(name = "academia", length = 10, nullable = false)
    @NotBlank(message = "Academia é obrigatória")
    private String academia;
    
    @Id
    @JsonProperty("codigo")
    @Column(name = "codigo", length = 100, nullable = false)
    @NotBlank(message = "Código é obrigatório")
    private String codigo;
    
    @JsonProperty("descricao")
    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;
    
    @JsonProperty("tipo")
    @Column(name = "tipo", length = 100)
    private String tipo;
    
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
    
    // Construtor padrão
    public Exercicio() {
        this.dataHoraInclusao = LocalDateTime.now();
        this.dataHoraAlteracao = LocalDateTime.now();
        this.dataHoraStatus = LocalDateTime.now();
    }
    
    // Construtor com parâmetros principais
    public Exercicio(String academia, String codigo, String descricao) {
        this();
        this.academia = academia;
        this.codigo = codigo;
        this.descricao = descricao;
    }
    
    // Getters e Setters
    public String getAcademia() { return academia; }
    public void setAcademia(String academia) { this.academia = academia; }
    
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    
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
    
    // Métodos de comparação dos dias de treino (mantendo consistência com Aluno)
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
    
    // Hook do ciclo de vida JPA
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
        return "Exercicio{" +
                "academia='" + academia + '\'' +
                ", codigo='" + codigo + '\'' +
                ", descricao='" + descricao + '\'' +
                ", tipo='" + tipo + '\'' +
                ", serie='" + serie + '\'' +
                ", repeticao='" + repeticao + '\'' +
                ", diasTreino='" + diasTreino + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
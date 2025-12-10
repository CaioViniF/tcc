package com.focusfit.aluno.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "aluno")
@IdClass(AlunoId.class)
public class Aluno {
    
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
    
    @JsonProperty("professor")
    @Column(name = "professor", length = 100, nullable = false)
    @NotBlank(message = "Professor é obrigatório")
    private String professor;
    
    @JsonProperty("nome")
    @Column(name = "nome", length = 100)
    private String nome;
    
    @JsonProperty("idade")
    @Column(name = "idade", precision = 6, scale = 2)
    private BigDecimal idade;
    
    @JsonProperty("altura")
    @Column(name = "altura", precision = 6, scale = 2)
    private BigDecimal altura;
    
    @JsonProperty("peso")
    @Column(name = "peso", precision = 6, scale = 2)
    private BigDecimal peso;
    
    @JsonProperty("imc")
    @Column(name = "imc", precision = 8, scale = 4)
    private BigDecimal imc;
    
    @JsonProperty("proposito")
    @Column(name = "proposito", length = 250)
    private String proposito;
    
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
    public Aluno() {
        this.dataHoraInclusao = LocalDateTime.now();
        this.dataHoraAlteracao = LocalDateTime.now();
        this.dataHoraStatus = LocalDateTime.now();
    }
    
    // Getters e Setters
    public String getAcademia() { return academia; }
    public void setAcademia(String academia) { this.academia = academia; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getProfessor() { return professor; }
    public void setProfessor(String professor) { this.professor = professor; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public BigDecimal getIdade() { return idade; }
    public void setIdade(BigDecimal idade) { this.idade = idade; }
    
    public BigDecimal getAltura() { return altura; }
    public void setAltura(BigDecimal altura) { 
        this.altura = altura; 
        calcularIMC();
    }
    
    public BigDecimal getPeso() { return peso; }
    public void setPeso(BigDecimal peso) { 
        this.peso = peso; 
        calcularIMC();
    }
    
    public BigDecimal getImc() { return imc; }
    public void setImc(BigDecimal imc) { this.imc = imc; }
    
    public String getProposito() { return proposito; }
    public void setProposito(String proposito) { this.proposito = proposito; }
    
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
    
    // Método para calcular IMC
    public void calcularIMC() {
        if (altura != null && peso != null && altura.compareTo(BigDecimal.ZERO) > 0) {
            // Converte altura de cm para metros
            BigDecimal alturaMetros = altura.divide(BigDecimal.valueOf(100), 4, java.math.RoundingMode.HALF_UP);
            BigDecimal alturaQuadrado = alturaMetros.multiply(alturaMetros);
            this.imc = peso.divide(alturaQuadrado, 4, java.math.RoundingMode.HALF_UP);
        }
    }
    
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
    
    @PrePersist
    @PreUpdate
    public void prePersist() {
        if (dataHoraInclusao == null) {
            dataHoraInclusao = LocalDateTime.now();
        }
        dataHoraAlteracao = LocalDateTime.now();
        calcularIMC();
    }
    
    @Override
    public String toString() {
        return "Aluno{" +
                "academia='" + academia + '\'' +
                ", username='" + username + '\'' +
                ", nome='" + nome + '\'' +
                ", diasTreino='" + diasTreino + '\'' +
                ", imc=" + imc +
                ", status='" + status + '\'' +
                '}';
    }
}
